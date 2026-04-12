package com.os.infrastructure.persistence.repository;

import com.os.infrastructure.persistence.entity.EquipmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataEquipmentRepository extends JpaRepository<EquipmentEntity, Long> {
}