package com.os.infrastructure.web.controller;

import com.os.infrastructure.web.dto.*;
import com.os.model.*;
import com.os.repository.EquipmentRepository;
import com.os.repository.ServiceHistoryRepository;
import com.os.repository.ServiceOrderRepository;
import com.os.repository.UserRepository;
import com.os.usecase.AddInterventionUseCase;
import com.os.usecase.CreateServiceOrderUseCase;
import com.os.usecase.UpdateServiceOrderStatusUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/service-orders")
@Tag(name = "Ordens de Servico", description = "Operacoes do ciclo de vida das ordens de servico")
public class ServiceOrderController {

    private final ServiceOrderRepository serviceOrderRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;
    private final ServiceHistoryRepository serviceHistoryRepository;
    private final CreateServiceOrderUseCase createServiceOrderUseCase;
    private final UpdateServiceOrderStatusUseCase updateServiceOrderStatusUseCase;
    private final AddInterventionUseCase addInterventionUseCase;

    public ServiceOrderController(
            ServiceOrderRepository serviceOrderRepository,
            EquipmentRepository equipmentRepository,
            UserRepository userRepository,
            ServiceHistoryRepository serviceHistoryRepository,
            CreateServiceOrderUseCase createServiceOrderUseCase,
            UpdateServiceOrderStatusUseCase updateServiceOrderStatusUseCase,
            AddInterventionUseCase addInterventionUseCase) {
        this.serviceOrderRepository = serviceOrderRepository;
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
        this.serviceHistoryRepository = serviceHistoryRepository;
        this.createServiceOrderUseCase = createServiceOrderUseCase;
        this.updateServiceOrderStatusUseCase = updateServiceOrderStatusUseCase;
        this.addInterventionUseCase = addInterventionUseCase;
    }

    @PostMapping
    @Operation(
            summary = "Criar ordem de servico",
            description = "Cria uma OS aberta, atribui automaticamente o tecnico com menor carga ativa e registra historico.")
    public ResponseEntity<ServiceOrderResponseDTO> createServiceOrder(
            @Valid @RequestBody ServiceOrderRequestDTO dto) {
        Equipment equipment = equipmentRepository.findById(dto.getEquipmentId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Equipamento não encontrado com id: " + dto.getEquipmentId()));

        User requester = userRepository.findById(dto.getRequesterId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Solicitante não encontrado com id: " + dto.getRequesterId()));

        ServiceOrder newOrder = new ServiceOrder(equipment, requester, dto.getDescription());
        ServiceOrder saved = createServiceOrderUseCase.execute(newOrder);

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponseDTO(saved));
    }

    @GetMapping
    @Operation(
            summary = "Listar ordens de servico",
            description = "Lista todas as OS ou filtra por status usando o parametro status.")
    public ResponseEntity<List<ServiceOrderResponseDTO>> getAllServiceOrders(
            @RequestParam(required = false) String status) {
        List<ServiceOrder> orders;

        if (status != null && !status.isEmpty()) {
            try {
                OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
                orders = serviceOrderRepository.findByStatus(orderStatus);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Status inválido: " + status);
            }
        } else {
            orders = serviceOrderRepository.findAll();
        }

        List<ServiceOrderResponseDTO> response = orders.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar ordem de servico por id",
            description = "Retorna os dados da OS e o historico ordenado por data.")
    public ResponseEntity<ServiceOrderResponseDTO> getServiceOrderById(@PathVariable Long id) {
        ServiceOrder order = serviceOrderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ordem de serviço não encontrada com id: " + id));

        ServiceOrderResponseDTO dto = toResponseDTO(order);

        // Include history ordered by timestamp
        List<ServiceHistory> historyList = serviceHistoryRepository.findByServiceOrderId(id);
        List<ServiceHistoryResponseDTO> historyDTOs = historyList.stream()
                .map(this::toHistoryDTO)
                .collect(Collectors.toList());
        dto.setHistory(historyDTOs);

        return ResponseEntity.ok(dto);
    }

    @PatchMapping("/{id}/status")
    @Operation(
            summary = "Alterar status da ordem de servico",
            description = "Altera o status respeitando as transicoes permitidas pelo dominio.")
    public ResponseEntity<ServiceOrderResponseDTO> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String newStatusStr = request.get("status");
        if (newStatusStr == null || newStatusStr.isEmpty()) {
            throw new IllegalArgumentException("Campo 'status' é obrigatório");
        }

        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(newStatusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Status inválido: " + newStatusStr);
        }

        ServiceOrder updated = updateServiceOrderStatusUseCase.execute(id, newStatus);
        return ResponseEntity.ok(toResponseDTO(updated));
    }

    @PostMapping("/{id}/interventions")
    @Operation(
            summary = "Adicionar intervencao",
            description = "Registra uma intervencao tecnica no historico da OS, se ela ainda estiver ativa.")
    public ResponseEntity<ServiceHistoryResponseDTO> addIntervention(
            @PathVariable Long id,
            @Valid @RequestBody InterventionRequestDTO dto) {
        ServiceHistory intervention = addInterventionUseCase.execute(id, dto.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED).body(toHistoryDTO(intervention));
    }

    private ServiceOrderResponseDTO toResponseDTO(ServiceOrder order) {
        ServiceOrderResponseDTO dto = new ServiceOrderResponseDTO();
        dto.setId(order.getId());
        dto.setDescription(order.getDescription());
        dto.setStatus(order.getStatus() != null ? order.getStatus().name() : null);
        dto.setCreatedAt(order.getCreatedAt());

        if (order.getEquipment() != null) {
            dto.setEquipmentId(order.getEquipment().getId());
            dto.setEquipmentName(order.getEquipment().getName());
        }

        if (order.getRequester() != null) {
            dto.setRequesterId(order.getRequester().getId());
            dto.setRequesterName(order.getRequester().getName());
        }

        if (order.getTechnician() != null) {
            dto.setTechnicianId(order.getTechnician().getId());
            dto.setTechnicianName(order.getTechnician().getName());
        }

        return dto;
    }

    private ServiceHistoryResponseDTO toHistoryDTO(ServiceHistory history) {
        ServiceHistoryResponseDTO dto = new ServiceHistoryResponseDTO();
        dto.setId(history.getId());
        dto.setEventType(history.getEventType());
        dto.setDescription(history.getDescription());
        dto.setTimestamp(history.getTimestamp());
        return dto;
    }
}
