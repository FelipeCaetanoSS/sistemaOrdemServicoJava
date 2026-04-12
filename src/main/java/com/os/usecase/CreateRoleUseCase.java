package com.os.usecase;

import com.os.model.UserRole;
import com.os.repository.RoleRepository;
import org.springframework.stereotype.Service;

@Service
public class CreateRoleUseCase {

    private final RoleRepository roleRepository;

    public CreateRoleUseCase(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public UserRole execute(String name) {
        // Check if role already exists
        if (roleRepository.findByName(name).isPresent()) {
            throw new IllegalStateException("Role já existe com o nome: " + name);
        }
        UserRole role = new UserRole(name);
        return roleRepository.save(role);
    }
}
