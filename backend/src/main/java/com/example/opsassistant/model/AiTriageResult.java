package com.example.opsassistant.model;

import java.util.List;

public record AiTriageResult(
        String summary,
        String category,
        String priority,
        List<String> suggestedActions
) {}