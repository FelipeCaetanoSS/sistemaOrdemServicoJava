package com.os.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public class EquipmentRequestDTO {
    @NotBlank(message = "Nome do equipamento é obrigatório")
    private String name;

    private String serialNumber;
    private String location;
    private Boolean active;

    public EquipmentRequestDTO() {
    }

    public EquipmentRequestDTO(String name, String serialNumber, String location, Boolean active) {
        this.name = name;
        this.serialNumber = serialNumber;
        this.location = location;
        this.active = active;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}