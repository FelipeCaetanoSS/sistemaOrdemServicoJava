package com.os.usecase;

import com.os.model.ServiceOrder;
import com.os.model.OrderStatus;
import com.os.model.User;
import com.os.model.UserRole;
import com.os.repository.ServiceOrderRepository;
import com.os.repository.UserRepository;
import java.util.List;

public class CreateServiceOrderUseCase {

    private final ServiceOrderRepository serviceOrderRepository;
    private final UserRepository userRepository;

    public CreateServiceOrderUseCase(ServiceOrderRepository serviceOrderRepository, UserRepository userRepository) {
        this.serviceOrderRepository = serviceOrderRepository;
        this.userRepository = userRepository;
    }

    public ServiceOrder execute(ServiceOrder newOrder) {
        UserRole technicianRole = new UserRole("TECNICO");
        List<User> technicians = userRepository.findActiveByRole(technicianRole);

        User selectedTechnician = null;
        long minOrders = Long.MAX_VALUE;

        for (User technician : technicians) {
            if (technician.getId() == null) continue;

            long countOpen = serviceOrderRepository.countByTechnicianIdAndStatus(technician.getId(), OrderStatus.ABERTA);
            long countInProgress = serviceOrderRepository.countByTechnicianIdAndStatus(technician.getId(), OrderStatus.EM_ANDAMENTO);
            long total = countOpen + countInProgress;

            if (total < minOrders) {
                minOrders = total;
                selectedTechnician = technician;
            }
        }

        newOrder.setTechnician(selectedTechnician);
        return serviceOrderRepository.save(newOrder);
    }
}