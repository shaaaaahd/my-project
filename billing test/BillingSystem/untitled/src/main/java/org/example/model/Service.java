package org.example.model;

import java.util.UUID;

public class Service {
    private UUID id;
    private UUID billerId;
    private String serviceName;
    private String description;
    private boolean isActive;

    public Service(UUID id, UUID billerId, String serviceName, String description, boolean isActive) {
        this.id = id;
        this.billerId = billerId;
        this.serviceName = serviceName;
        this.description = description;
        this.isActive = isActive;
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public UUID getBillerId() {
        return billerId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return isActive;
    }

    // toString لعرض الخدمة في الـ Main
    @Override
    public String toString() {
        return "Service: " + serviceName + " (Description: " + (description != null ? description : "No description") + ")";
    }
}