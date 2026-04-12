package com.os.infrastructure.persistence.repository;

import com.os.infrastructure.persistence.entity.RoleEntity;
import com.os.model.UserRole;
import com.os.repository.RoleRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class RoleRepositoryAdapter implements RoleRepository {

    private final SpringDataRoleRepository springDataRepo;

    public RoleRepositoryAdapter(SpringDataRoleRepository springDataRepo) {
        this.springDataRepo = springDataRepo;
    }

    @Override
    public UserRole save(UserRole role) {
        RoleEntity entity = toEntity(role);
        RoleEntity saved = springDataRepo.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<UserRole> findById(Long id) {
        return springDataRepo.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<UserRole> findByName(String name) {
        return springDataRepo.findByName(name).map(this::toDomain);
    }

    @Override
    public List<UserRole> findAll() {
        return springDataRepo.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private UserRole toDomain(RoleEntity entity) {
        if (entity == null) return null;
        UserRole role = new UserRole();
        role.setId(entity.getId());
        role.setName(entity.getName());
        return role;
    }

    private RoleEntity toEntity(UserRole domain) {
        if (domain == null) return null;
        RoleEntity entity = new RoleEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        return entity;
    }
}
