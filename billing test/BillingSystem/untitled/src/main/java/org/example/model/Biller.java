package org.example.model;

import java.util.UUID;
import java.time.LocalDateTime;

public class Biller {
    private UUID id;
    private String billerName;
    private String type;
    private String country;
    private LocalDateTime createdAt;

    public Biller() {}

    public Biller(UUID id, String billerName, String type, String country, LocalDateTime createdAt) {
        this.id = id;
        this.billerName = billerName;
        this.type = type;
        this.country = country;
        this.createdAt = createdAt;
    }

    public Biller(String billerName, String type, String country) {
        this.billerName = billerName;
        this.type = type;
        this.country = country;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getBillerName() {
        return billerName;
    }

    public void setBillerName(String billerName) {
        this.billerName = billerName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
