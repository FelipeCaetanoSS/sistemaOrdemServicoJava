package com.os.infrastructure.persistence.repository;

import com.os.infrastructure.persistence.entity.ServiceHistoryEntity;
import com.os.infrastructure.persistence.entity.ServiceOrderEntity;
import com.os.model.ServiceHistory;
import com.os.model.ServiceOrder;
import com.os.repository.ServiceHistoryRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class ServiceHistoryRepositoryAdapter implements ServiceHistoryRepository {

    private final SpringDataServiceHistoryRepository springDataRepo;

    public ServiceHistoryRepositoryAdapter(SpringDataServiceHistoryRepository springDataRepo) {
        this.springDataRepo = springDataRepo;
    }

    @Override
    public ServiceHistory save(ServiceHistory history) {
        ServiceHistoryEntity entity = toEntity(history);
        ServiceHistoryEntity saved = springDataRepo.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<ServiceHistory> findByServiceOrderId(Long serviceOrderId) {
        return springDataRepo.findByServiceOrderIdOrderByTimestampAsc(serviceOrderId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private ServiceHistory toDomain(ServiceHistoryEntity entity) {
        if (entity == null) return null;
        ServiceHistory history = new ServiceHistory();
        history.setId(entity.getId());
        history.setEventType(entity.getEventType());
        history.setDescription(entity.getDescription());
        history.setTimestamp(entity.getTimestamp());

        if (entity.getServiceOrder() != null) {
            ServiceOrder order = new ServiceOrder();
            order.setId(entity.getServiceOrder().getId());
            history.setServiceOrder(order);
        }
        return history;
    }

    private ServiceHistoryEntity toEntity(ServiceHistory domain) {
        if (domain == null) return null;
        ServiceHistoryEntity entity = new ServiceHistoryEntity();
        entity.setId(domain.getId());
        entity.setEventType(domain.getEventType());
        entity.setDescription(domain.getDescription());
        entity.setTimestamp(domain.getTimestamp());

        if (domain.getServiceOrder() != null) {
            ServiceOrderEntity orderEntity = new ServiceOrderEntity();
            orderEntity.setId(domain.getServiceOrder().getId());
            entity.setServiceOrder(orderEntity);
        }
        return entity;
    }
}
