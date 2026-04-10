package com.os.repository;

import com.os.model.User;
import com.os.model.UserRole;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(Long id);
    Optional<User> findByEmail(String email);
    List<User> findAll();
    void deleteById(Long id);
    List<User> findByRole(UserRole role);
    List<User> findActiveByRole(UserRole role);
    List<User> findActiveByRoleName(String roleName);
}