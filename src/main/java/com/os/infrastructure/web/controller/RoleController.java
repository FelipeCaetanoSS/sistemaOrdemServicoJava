package com.os.infrastructure.web.controller;

import com.os.infrastructure.web.dto.RoleRequestDTO;
import com.os.model.UserRole;
import com.os.repository.RoleRepository;
import com.os.usecase.CreateRoleUseCase;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleRepository roleRepository;
    private final CreateRoleUseCase createRoleUseCase;

    public RoleController(RoleRepository roleRepository, CreateRoleUseCase createRoleUseCase) {
        this.roleRepository = roleRepository;
        this.createRoleUseCase = createRoleUseCase;
    }

    @PostMapping
    public ResponseEntity<UserRole> createRole(@Valid @RequestBody RoleRequestDTO dto) {
        UserRole created = createRoleUseCase.execute(dto.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<UserRole>> getAllRoles() {
        return ResponseEntity.ok(roleRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserRole> getRoleById(@PathVariable Long id) {
        UserRole role = roleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Role não encontrada com id: " + id));
        return ResponseEntity.ok(role);
    }
}
