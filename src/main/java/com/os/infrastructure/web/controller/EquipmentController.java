package com.os.infrastructure.web.controller;

import com.os.infrastructure.web.dto.EquipmentRequestDTO;
import com.os.model.Equipment;
import com.os.repository.EquipmentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipments")
@Tag(name = "Equipamentos", description = "Operacoes para cadastro e consulta de equipamentos")
public class EquipmentController {

    private final EquipmentRepository equipmentRepository;

    public EquipmentController(EquipmentRepository equipmentRepository) {
        this.equipmentRepository = equipmentRepository;
    }

    @PostMapping
    @Operation(summary = "Criar equipamento", description = "Cadastra um equipamento que pode receber ordens de servico.")
    public ResponseEntity<Equipment> createEquipment(@Valid @RequestBody EquipmentRequestDTO dto) {
        Equipment equipment = new Equipment();
        equipment.setName(dto.getName());
        equipment.setSerialNumber(dto.getSerialNumber());
        equipment.setLocation(dto.getLocation());
        equipment.setActive(dto.getActive() != null ? dto.getActive() : true);
        
        Equipment saved = equipmentRepository.save(equipment);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    @Operation(summary = "Listar equipamentos", description = "Retorna todos os equipamentos cadastrados.")
    public ResponseEntity<List<Equipment>> getAllEquipments() {
        return ResponseEntity.ok(equipmentRepository.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar equipamento por id", description = "Retorna um equipamento pelo identificador.")
    public ResponseEntity<Equipment> getEquipmentById(@PathVariable Long id) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Equipamento não encontrado com id: " + id));
        return ResponseEntity.ok(equipment);
    }
}
