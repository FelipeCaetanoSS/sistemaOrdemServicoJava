package com.os.usecase;

import com.os.model.OrderStatus;
import com.os.model.ServiceHistory;
import com.os.model.ServiceOrder;
import com.os.repository.ServiceHistoryRepository;
import com.os.repository.ServiceOrderRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AddInterventionUseCase {

    private final ServiceOrderRepository serviceOrderRepository;
    private final ServiceHistoryRepository serviceHistoryRepository;

    public AddInterventionUseCase(
            ServiceOrderRepository serviceOrderRepository,
            ServiceHistoryRepository serviceHistoryRepository) {
        this.serviceOrderRepository = serviceOrderRepository;
        this.serviceHistoryRepository = serviceHistoryRepository;
    }

    public ServiceHistory execute(Long serviceOrderId, String description) {
        ServiceOrder order = serviceOrderRepository.findById(serviceOrderId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ordem de serviço não encontrada com id: " + serviceOrderId));

        if (order.getStatus() == OrderStatus.FINISHED || order.getStatus() == OrderStatus.CANCELED) {
            throw new IllegalStateException(
                    "Não é possível adicionar intervenção em OS com status: " + order.getStatus());
        }

        ServiceHistory intervention = new ServiceHistory(order, "INTERVENTION", description);
        return serviceHistoryRepository.save(intervention);
    }
}
