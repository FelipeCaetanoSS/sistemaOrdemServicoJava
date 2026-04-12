package com.os.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public class InterventionRequestDTO {
    @NotBlank(message = "Descrição da intervenção é obrigatória")
    private String description;

    public InterventionRequestDTO() {
    }

    public InterventionRequestDTO(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
