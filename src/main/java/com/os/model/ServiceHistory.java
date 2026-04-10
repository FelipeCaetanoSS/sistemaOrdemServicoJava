package com.os.model;

import java.time.LocalDateTime;

public class ServiceHistory {
    private Long id;
    private ServiceOrder serviceOrder;
    private String description;
    private LocalDateTime timestamp;
    private User author;

    public ServiceHistory() {
    }

    public ServiceHistory(ServiceOrder serviceOrder, String description, User author) {
        this.serviceOrder = serviceOrder;
        this.description = description;
        this.author = author;
        this.timestamp = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ServiceOrder getServiceOrder() {
        return serviceOrder;
    }

    public void setServiceOrder(ServiceOrder serviceOrder) {
        this.serviceOrder = serviceOrder;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ServiceHistory that = (ServiceHistory) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "ServiceHistory{" +
                "id=" + id +
                ", serviceOrder=" + serviceOrder +
                ", description='" + description + '\'' +
                ", timestamp=" + timestamp +
                ", author=" + author +
                '}';
    }
}