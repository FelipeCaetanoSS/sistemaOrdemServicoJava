package com.os.usecase;

import com.os.model.ServiceOrder;
import com.os.model.OrderStatus;
import com.os.model.User;
import com.os.repository.ServiceOrderRepository;
import com.os.repository.UserRepository;
import com.os.repository.ServiceHistoryRepository;
import com.os.model.ServiceHistory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class CreateServiceOrderUseCase {

    private final ServiceOrderRepository serviceOrderRepository;
    private final UserRepository userRepository;
    private final ServiceHistoryRepository serviceHistoryRepository;

    public CreateServiceOrderUseCase(
            ServiceOrderRepository serviceOrderRepository,
            UserRepository userRepository,
            ServiceHistoryRepository serviceHistoryRepository) {
        this.serviceOrderRepository = serviceOrderRepository;
        this.userRepository = userRepository;
        this.serviceHistoryRepository = serviceHistoryRepository;
    }

    public ServiceOrder execute(ServiceOrder newOrder) {
        // Find available technicians (active users with role TECNICO)
        List<User> technicians = userRepository.findActiveByRoleName("TECNICO");

        List<OrderStatus> activeStatuses = Arrays.asList(OrderStatus.OPEN, OrderStatus.IN_PROGRESS);

        User selectedTechnician = null;
        long minOrders = Long.MAX_VALUE;

        for (User technician : technicians) {
            if (technician.getId() == null) continue;

            long total = serviceOrderRepository.countByTechnicianIdAndStatusIn(
                    technician.getId(), activeStatuses);

            if (total < minOrders) {
                minOrders = total;
                selectedTechnician = technician;
            }
        }

        newOrder.setTechnician(selectedTechnician);

        // Persist the service order
        ServiceOrder saved = serviceOrderRepository.save(newOrder);

        // Record history: OS created
        ServiceHistory createdHistory = new ServiceHistory(saved, "CREATED",
                "OS criada - " + saved.getDescription());
        serviceHistoryRepository.save(createdHistory);

        // Record history: technician assignment
        if (selectedTechnician != null) {
            ServiceHistory assignedHistory = new ServiceHistory(saved, "ASSIGNED",
                    "Técnico atribuído: " + selectedTechnician.getName());
            serviceHistoryRepository.save(assignedHistory);
        } else {
            ServiceHistory assignedHistory = new ServiceHistory(saved, "ASSIGNED",
                    "Sem técnico disponível no momento");
            serviceHistoryRepository.save(assignedHistory);
        }

        return saved;
    }
}