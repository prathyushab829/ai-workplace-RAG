package com.example.opsassistant.service;

import com.example.opsassistant.model.WorkRequest;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class InMemoryStore {
    private final Map<String, WorkRequest> db = new ConcurrentHashMap<>();

    public WorkRequest save(WorkRequest req) {
        db.put(req.getId(), req);
        return req;
    }

    public Optional<WorkRequest> findById(String id) {
        return Optional.ofNullable(db.get(id));
    }

    public List<WorkRequest> list(String status, String priority, String category) {
        return db.values().stream()
                .filter(r -> status == null || status.isBlank() || r.getStatus().equalsIgnoreCase(status))
                .filter(r -> priority == null || priority.isBlank() || (r.getPriority() != null && r.getPriority().equalsIgnoreCase(priority)))
                .filter(r -> category == null || category.isBlank() || (r.getCategory() != null && r.getCategory().equalsIgnoreCase(category)))
                .sorted(Comparator.comparing(WorkRequest::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }
}