package com.os.infrastructure.persistence.repository;

import com.os.infrastructure.persistence.entity.EquipmentEntity;
import com.os.infrastructure.persistence.entity.ServiceOrderEntity;
import com.os.infrastructure.persistence.entity.UserEntity;
import com.os.model.*;
import com.os.repository.ServiceOrderRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class ServiceOrderRepositoryAdapter implements ServiceOrderRepository {

    private final SpringDataServiceOrderRepository springDataRepo;

    public ServiceOrderRepositoryAdapter(SpringDataServiceOrderRepository springDataRepo) {
        this.springDataRepo = springDataRepo;
    }

    @Override
    public ServiceOrder save(ServiceOrder serviceOrder) {
        ServiceOrderEntity entity = toEntity(serviceOrder);
        ServiceOrderEntity saved = springDataRepo.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<ServiceOrder> findById(Long id) {
        return springDataRepo.findById(id).map(this::toDomain);
    }

    @Override
    public List<ServiceOrder> findAll() {
        return springDataRepo.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ServiceOrder> findByStatus(OrderStatus status) {
        return springDataRepo.findByStatus(status).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ServiceOrder> findByTechnicianId(Long technicianId) {
        return springDataRepo.findByTechnicianId(technicianId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public long countByTechnicianIdAndStatus(Long technicianId, OrderStatus status) {
        return springDataRepo.countByTechnicianIdAndStatus(technicianId, status);
    }

    @Override
    public long countByTechnicianIdAndStatusIn(Long technicianId, List<OrderStatus> statuses) {
        return springDataRepo.countByTechnicianIdAndStatusIn(technicianId, statuses);
    }

    private ServiceOrder toDomain(ServiceOrderEntity entity) {
        if (entity == null) return null;

        ServiceOrder order = new ServiceOrder();
        order.setId(entity.getId());
        order.setDescription(entity.getDescription());
        order.setStatus(entity.getStatus());
        order.setCreatedAt(entity.getCreatedAt());

        if (entity.getEquipment() != null) {
            Equipment eq = new Equipment();
            eq.setId(entity.getEquipment().getId());
            eq.setName(entity.getEquipment().getName());
            eq.setSerialNumber(entity.getEquipment().getSerialNumber());
            eq.setLocation(entity.getEquipment().getLocation());
            eq.setActive(entity.getEquipment().getActive());
            order.setEquipment(eq);
        }

        if (entity.getRequester() != null) {
            order.setRequester(toUserDomain(entity.getRequester()));
        }

        if (entity.getTechnician() != null) {
            order.setTechnician(toUserDomain(entity.getTechnician()));
        }

        return order;
    }

    private User toUserDomain(UserEntity entity) {
        if (entity == null) return null;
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

    private ServiceOrderEntity toEntity(ServiceOrder domain) {
        if (domain == null) return null;

        ServiceOrderEntity entity = new ServiceOrderEntity();
        entity.setId(domain.getId());
        entity.setDescription(domain.getDescription());
        entity.setStatus(domain.getStatus());
        entity.setCreatedAt(domain.getCreatedAt());

        if (domain.getEquipment() != null) {
            EquipmentEntity eq = new EquipmentEntity();
            eq.setId(domain.getEquipment().getId());
            eq.setName(domain.getEquipment().getName());
            eq.setSerialNumber(domain.getEquipment().getSerialNumber());
            eq.setLocation(domain.getEquipment().getLocation());
            eq.setActive(domain.getEquipment().getActive());
            entity.setEquipment(eq);
        }

        if (domain.getRequester() != null) {
            entity.setRequester(toUserEntity(domain.getRequester()));
        }

        if (domain.getTechnician() != null) {
            entity.setTechnician(toUserEntity(domain.getTechnician()));
        }

        return entity;
    }

    private UserEntity toUserEntity(User domain) {
        if (domain == null) return null;
        UserEntity entity = new UserEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setEmail(domain.getEmail());
        entity.setActive(domain.getActive());
        return entity;
    }
}
