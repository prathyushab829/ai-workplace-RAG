package com.example.opsassistant.service;

import com.example.opsassistant.model.AiTriageResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;

@Service
public class AiService {
    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();
    private final static org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiService.class);

    @Value("${app.openai.apiKey:}")
    private String apiKey;

    @Value("${app.openai.enabled:true}")
    private boolean enabled;

    public AiTriageResult triage(String title, String description, String location) {
        // Fallback (still useful if no key)
        log.info("Triage request - Title: {}, Description: {}, Location: {}", title, description, location);
        if (!enabled || apiKey == null || apiKey.isBlank()) {
            return new AiTriageResult(
                    "Request: " + title,
                    "Other",
                    "Medium",
                    List.of("Review details", "Assign owner", "Follow up with requester")
            );
        }

        // Step 1: Retrieve relevant docs (from DB / vector DB / search)
        List<String> docs = documentService.searchRelevantDocs(title);

        // Step 2: Build context
        String context = String.join("\n", docs);

        // Use OpenAI Responses API style via HTTP (kept minimal)
        // Step 3: Create prompt with context
        String system = """
            You are an assistant helping triage requests.

            Context:
            %s

            Request:
            %s

            Provide category, priority and actions.
            """.formatted(context, title);
        String user = "Title: %s\nDescription: %s\nLocation: %s".formatted(title, description, location);

        String payload = """
      {
        "model": "gpt-4.1-mini",
        "input": [
          {"role":"system","content":[{"type":"input_text","text":%s}]},
          {"role":"user","content":[{"type":"input_text","text":%s}]}
        ]
      }
      """.formatted(toJsonString(system), toJsonString(user));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        HttpEntity<String> entity = new HttpEntity<>(payload, headers);

        // Add basic retry logic for 429 Too Many Requests (exponential backoff)
        ResponseEntity<String> res = null;
        int maxAttempts = 3;
        long baseBackoffMs = 1000L;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                res = rest.postForEntity("https://api.openai.com/v1/responses", entity, String.class);
                break; // success
            } catch (HttpClientErrorException e) {
                if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                    log.warn("OpenAI rate limit (429) on attempt {}/{}. Backing off...", attempt, maxAttempts);
                    if (attempt == maxAttempts) {
                        log.error("Exceeded max retry attempts due to rate limiting: {}", e.getMessage());
                        return new AiTriageResult(
                                "Request: " + title,
                                "Other",
                                "Medium",
                                List.of("Review details", "Assign owner", "Follow up with requester")
                        );
                    }
                    try {
                        Thread.sleep(baseBackoffMs * (1L << (attempt - 1)));
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return new AiTriageResult(
                                "Request: " + title,
                                "Other",
                                "Medium",
                                List.of("Review details", "Assign owner", "Follow up with requester")
                        );
                    }
                    continue;
                } else {
                    log.error("OpenAI client error: {}", e.getMessage());
                    return new AiTriageResult(
                            "Request: " + title,
                            "Other",
                            "Medium",
                            List.of("Review details", "Assign owner", "Follow up with requester")
                    );
                }
            } catch (Exception e) {
                log.error("Unexpected error calling OpenAI: {}", e.getMessage());
                return new AiTriageResult(
                        "Request: " + title,
                        "Other",
                        "Medium",
                        List.of("Review details", "Assign owner", "Follow up with requester")
                );
            }
        }

        try {
            JsonNode root = mapper.readTree(res.getBody());
            // Extract the text output (Responses API)
            String text = root.at("/output/0/content/0/text").asText();
            JsonNode triageJson = mapper.readTree(text);
            log.info("Triage result - Summary: {}, Category: {}, Priority: {}, Suggested Actions: {}",
                    triageJson.path("summary").asText(),
                    triageJson.path("category").asText(),
                    triageJson.path("priority").asText(),
                    triageJson.path("suggestedActions").toString()
            );
            return new AiTriageResult(
                    triageJson.path("summary").asText(),
                    triageJson.path("category").asText(),
                    triageJson.path("priority").asText(),
                    mapper.convertValue(triageJson.path("suggestedActions"), mapper.getTypeFactory().constructCollectionType(List.class, String.class))
            );
        } catch (Exception e) {
            return new AiTriageResult(
                    "Request: " + title,
                    "Other",
                    "Medium",
                    List.of("Review details", "Assign owner", "Follow up with requester")
            );
        }
    }

    private String toJsonString(String s) {
        try {
            return mapper.writeValueAsString(s);
        } catch (Exception e) {
            return "\"\"";
        }
    }
}