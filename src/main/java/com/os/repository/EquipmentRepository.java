package com.os.repository;

import com.os.model.Equipment;
import java.util.List;
import java.util.Optional;

public interface EquipmentRepository {
    Equipment save(Equipment equipment);
    Optional<Equipment> findById(Long id);
    List<Equipment> findAll();
    void deleteById(Long id);
    List<Equipment> findByActive(Boolean active);
}