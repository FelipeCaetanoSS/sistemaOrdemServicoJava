package com.os.usecase;

import com.os.model.OrderStatus;
import com.os.model.ServiceHistory;
import com.os.model.ServiceOrder;
import com.os.repository.ServiceHistoryRepository;
import com.os.repository.ServiceOrderRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UpdateServiceOrderStatusUseCase {

    private final ServiceOrderRepository serviceOrderRepository;
    private final ServiceHistoryRepository serviceHistoryRepository;

    public UpdateServiceOrderStatusUseCase(
            ServiceOrderRepository serviceOrderRepository,
            ServiceHistoryRepository serviceHistoryRepository) {
        this.serviceOrderRepository = serviceOrderRepository;
        this.serviceHistoryRepository = serviceHistoryRepository;
    }

    public ServiceOrder execute(Long serviceOrderId, OrderStatus newStatus) {
        ServiceOrder order = serviceOrderRepository.findById(serviceOrderId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ordem de serviço não encontrada com id: " + serviceOrderId));

        OrderStatus currentStatus = order.getStatus();

        if (!currentStatus.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    "Transição de status inválida: " + currentStatus + " → " + newStatus +
                    ". Transições permitidas: " + currentStatus.getAllowedTransitions());
        }

        order.setStatus(newStatus);
        ServiceOrder updated = serviceOrderRepository.save(order);

        // Record status change in history
        ServiceHistory history = new ServiceHistory(updated, "STATUS_CHANGED",
                "Status alterado: " + currentStatus + " → " + newStatus);
        serviceHistoryRepository.save(history);

        return updated;
    }
}
