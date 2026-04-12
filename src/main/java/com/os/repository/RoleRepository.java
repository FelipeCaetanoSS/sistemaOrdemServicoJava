package com.os.repository;

import com.os.model.UserRole;
import java.util.List;
import java.util.Optional;

public interface RoleRepository {
    UserRole save(UserRole role);
    Optional<UserRole> findById(Long id);
    Optional<UserRole> findByName(String name);
    List<UserRole> findAll();
}
