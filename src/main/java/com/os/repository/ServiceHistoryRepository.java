package com.os.repository;

import com.os.model.ServiceHistory;
import com.os.model.ServiceOrder;
import java.util.List;

public interface ServiceHistoryRepository {
    ServiceHistory save(ServiceHistory history);
    List<ServiceHistory> findByServiceOrder(ServiceOrder serviceOrder);
    List<ServiceHistory> findByServiceOrderId(Long serviceOrderId);
}