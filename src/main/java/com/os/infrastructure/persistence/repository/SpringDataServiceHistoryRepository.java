package com.os.infrastructure.persistence.repository;

import com.os.infrastructure.persistence.entity.ServiceHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataServiceHistoryRepository extends JpaRepository<ServiceHistoryEntity, Long> {
    List<ServiceHistoryEntity> findByServiceOrderIdOrderByTimestampAsc(Long serviceOrderId);
}
