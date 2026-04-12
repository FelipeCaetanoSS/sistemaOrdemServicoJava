package com.os.infrastructure.persistence.repository;

import com.os.infrastructure.persistence.entity.ServiceOrderEntity;
import com.os.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataServiceOrderRepository extends JpaRepository<ServiceOrderEntity, Long> {
    List<ServiceOrderEntity> findByStatus(OrderStatus status);
    List<ServiceOrderEntity> findByTechnicianId(Long technicianId);
    long countByTechnicianIdAndStatus(Long technicianId, OrderStatus status);
    long countByTechnicianIdAndStatusIn(Long technicianId, List<OrderStatus> statuses);
}
