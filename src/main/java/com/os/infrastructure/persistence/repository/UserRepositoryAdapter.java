package com.os.infrastructure.persistence.repository;

import com.os.infrastructure.persistence.entity.RoleEntity;
import com.os.infrastructure.persistence.entity.UserEntity;
import com.os.model.User;
import com.os.model.UserRole;
import com.os.repository.UserRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class UserRepositoryAdapter implements UserRepository {

    private final SpringDataUserRepository springDataUserRepository;

    public UserRepositoryAdapter(SpringDataUserRepository springDataUserRepository) {
        this.springDataUserRepository = springDataUserRepository;
    }

    @Override
    public User save(User user) {
        UserEntity entity = toEntity(user);
        UserEntity savedEntity = springDataUserRepository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<User> findById(Long id) {
        return springDataUserRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return springDataUserRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public List<User> findAll() {
        return springDataUserRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        springDataUserRepository.deleteById(id);
    }

    @Override
    public List<User> findByRole(UserRole role) {
        RoleEntity roleEntity = toRoleEntity(role);
        return springDataUserRepository.findByRole(roleEntity).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findActiveByRole(UserRole role) {
        RoleEntity roleEntity = toRoleEntity(role);
        return springDataUserRepository.findByActiveTrueAndRole(roleEntity).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findActiveByRoleName(String roleName) {
        return springDataUserRepository.findByActiveTrueAndRole_Name(roleName).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        User user = new User();
        user.setId(entity.getId());
        user.setName(entity.getName());
        user.setEmail(entity.getEmail());
        user.setActive(entity.getActive());
        if (entity.getRole() != null) {
            UserRole role = new UserRole();
            role.setId(entity.getRole().getId());
            role.setName(entity.getRole().getName());
            user.setRole(role);
        }
        return user;
    }

    private UserEntity toEntity(User domain) {
        if (domain == null) {
            return null;
        }
        UserEntity entity = new UserEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setEmail(domain.getEmail());
        entity.setActive(domain.getActive());
        if (domain.getRole() != null) {
            entity.setRole(toRoleEntity(domain.getRole()));
        }
        return entity;
    }

    private RoleEntity toRoleEntity(UserRole domainRole) {
        if (domainRole == null) {
            return null;
        }
        RoleEntity roleEntity = new RoleEntity();
        roleEntity.setId(domainRole.getId());
        roleEntity.setName(domainRole.getName());
        return roleEntity;
    }
}
