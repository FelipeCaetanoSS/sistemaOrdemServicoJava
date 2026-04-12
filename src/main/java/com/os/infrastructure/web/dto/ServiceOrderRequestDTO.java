package com.os.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ServiceOrderRequestDTO {
    @NotNull(message = "equipmentId é obrigatório")
    private Long equipmentId;

    @NotNull(message = "requesterId é obrigatório")
    private Long requesterId;

    @NotBlank(message = "Descrição é obrigatória")
    private String description;

    public ServiceOrderRequestDTO() {
    }

    public ServiceOrderRequestDTO(Long equipmentId, Long requesterId, String description) {
        this.equipmentId = equipmentId;
        this.requesterId = requesterId;
        this.description = description;
    }

    public Long getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Long equipmentId) {
        this.equipmentId = equipmentId;
    }

    public Long getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(Long requesterId) {
        this.requesterId = requesterId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}