package com.os.repository;

import com.os.model.ServiceHistory;
import java.util.List;

public interface ServiceHistoryRepository {
    ServiceHistory save(ServiceHistory history);
    List<ServiceHistory> findByServiceOrderId(Long serviceOrderId);
}