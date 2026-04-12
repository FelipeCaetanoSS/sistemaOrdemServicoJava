package com.os.repository;

import com.os.model.ServiceOrder;
import com.os.model.OrderStatus;
import java.util.List;
import java.util.Optional;

public interface ServiceOrderRepository {
    ServiceOrder save(ServiceOrder serviceOrder);
    Optional<ServiceOrder> findById(Long id);
    List<ServiceOrder> findAll();
    List<ServiceOrder> findByStatus(OrderStatus status);
    List<ServiceOrder> findByTechnicianId(Long technicianId);
    long countByTechnicianIdAndStatus(Long technicianId, OrderStatus status);
    long countByTechnicianIdAndStatusIn(Long technicianId, List<OrderStatus> statuses);
}