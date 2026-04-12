package com.os.infrastructure.persistence.repository;

import com.os.infrastructure.persistence.entity.RoleEntity;
import com.os.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpringDataUserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);
    List<UserEntity> findByRole(RoleEntity role);
    List<UserEntity> findByActiveTrueAndRole(RoleEntity role);
    List<UserEntity> findByActiveTrueAndRole_Name(String roleName);
}
