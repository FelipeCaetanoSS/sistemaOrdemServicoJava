package com.os.infrastructure.persistence.repository;

import com.os.infrastructure.persistence.entity.EquipmentEntity;
import com.os.model.Equipment;
import com.os.repository.EquipmentRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class EquipmentRepositoryAdapter implements EquipmentRepository {

    private final SpringDataEquipmentRepository springDataEquipmentRepository;

    public EquipmentRepositoryAdapter(SpringDataEquipmentRepository springDataEquipmentRepository) {
        this.springDataEquipmentRepository = springDataEquipmentRepository;
    }

    @Override
    public Equipment save(Equipment equipment) {
        EquipmentEntity entity = toEntity(equipment);
        EquipmentEntity savedEntity = springDataEquipmentRepository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Equipment> findById(Long id) {
        return springDataEquipmentRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Equipment> findAll() {
        return springDataEquipmentRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        springDataEquipmentRepository.deleteById(id);
    }

    @Override
    public List<Equipment> findByActive(Boolean active) {
        return springDataEquipmentRepository.findAll().stream()
                .filter(e -> active.equals(e.getActive()))
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private Equipment toDomain(EquipmentEntity entity) {
        if (entity == null) {
            return null;
        }
        Equipment equipment = new Equipment();
        equipment.setId(entity.getId());
        equipment.setName(entity.getName());
        equipment.setSerialNumber(entity.getSerialNumber());
        equipment.setLocation(entity.getLocation());
        equipment.setActive(entity.getActive());
        return equipment;
    }

    private EquipmentEntity toEntity(Equipment domain) {
        if (domain == null) {
            return null;
        }
        EquipmentEntity entity = new EquipmentEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setSerialNumber(domain.getSerialNumber());
        entity.setLocation(domain.getLocation());
        entity.setActive(domain.getActive());
        return entity;
    }
}