package com.example.opsassistant.model;

import java.time.Instant;
import java.util.UUID;

public class WorkRequest {
    private final String id = "req_" + UUID.randomUUID();
    private String title;
    private String description;
    private String location;
    private String status = "Open";
    private Instant createdAt = Instant.now();

    // AI fields
    private String summary;
    private String category;
    private String priority;

    public WorkRequest(String title, String description, String location) {
        this.title = title;
        this.description = description;
        this.location = location;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

    public String getSummary() { return summary; }
    public String getCategory() { return category; }
    public String getPriority() { return priority; }

    public void setStatus(String status) { this.status = status; }
    public void setSummary(String summary) { this.summary = summary; }
    public void setCategory(String category) { this.category = category; }
    public void setPriority(String priority) { this.priority = priority; }
}