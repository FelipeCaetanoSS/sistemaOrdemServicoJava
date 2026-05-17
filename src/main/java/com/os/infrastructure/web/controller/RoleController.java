package com.os.infrastructure.web.controller;

import com.os.infrastructure.web.dto.RoleRequestDTO;
import com.os.model.UserRole;
import com.os.repository.RoleRepository;
import com.os.usecase.CreateRoleUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@Tag(name = "Roles", description = "Operacoes para cadastro e consulta de perfis de usuario")
public class RoleController {

    private final RoleRepository roleRepository;
    private final CreateRoleUseCase createRoleUseCase;

    public RoleController(RoleRepository roleRepository, CreateRoleUseCase createRoleUseCase) {
        this.roleRepository = roleRepository;
        this.createRoleUseCase = createRoleUseCase;
    }

    @PostMapping
    @Operation(summary = "Criar role", description = "Cria um perfil de usuario, como TECNICO ou SOLICITANTE.")
    public ResponseEntity<UserRole> createRole(@Valid @RequestBody RoleRequestDTO dto) {
        UserRole created = createRoleUseCase.execute(dto.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @Operation(summary = "Listar roles", description = "Retorna todos os perfis de usuario cadastrados.")
    public ResponseEntity<List<UserRole>> getAllRoles() {
        return ResponseEntity.ok(roleRepository.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar role por id", description = "Retorna um perfil de usuario pelo identificador.")
    public ResponseEntity<UserRole> getRoleById(@PathVariable Long id) {
        UserRole role = roleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Role não encontrada com id: " + id));
        return ResponseEntity.ok(role);
    }
}
