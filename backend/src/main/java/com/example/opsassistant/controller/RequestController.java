package com.example.opsassistant.controller;

import com.example.opsassistant.model.*;
import com.example.opsassistant.service.AiService;
import com.example.opsassistant.service.InMemoryStore;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class RequestController {
    private final InMemoryStore store;
    private final AiService ai;

    public RequestController(InMemoryStore store, AiService ai) {
        this.store = store;
        this.ai = ai;
    }

    @PostMapping
    public ResponseEntity<WorkRequest> create(@Valid @RequestBody CreateRequestDto dto) {
        WorkRequest req = new WorkRequest(dto.title(), dto.description(), dto.location());
        AiTriageResult triage = ai.triage(dto.title(), dto.description(), dto.location());

        req.setSummary(triage.summary());
        req.setCategory(triage.category());
        req.setPriority(triage.priority());

        store.save(req);
        return ResponseEntity.ok(req);
    }

    @GetMapping
    public ResponseEntity<List<WorkRequest>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String category
    ) {
        return ResponseEntity.ok(store.list(status, priority, category));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<WorkRequest> updateStatus(@PathVariable String id, @Valid @RequestBody UpdateStatusDto dto) {
        WorkRequest req = store.findById(id).orElse(null);
        if (req == null) return ResponseEntity.notFound().build();
        req.setStatus(dto.status());
        return ResponseEntity.ok(req);
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok().body("{\"status\":\"ok\"}");
    }
}