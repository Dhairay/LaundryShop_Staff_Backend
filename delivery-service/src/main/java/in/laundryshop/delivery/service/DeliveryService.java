package in.laundryshop.delivery.service;

import in.laundryshop.common.enums.TaskStatus;
import in.laundryshop.common.enums.TaskType;
import in.laundryshop.common.exception.BusinessException;
import in.laundryshop.common.exception.ResourceNotFoundException;
import in.laundryshop.common.utils.OrderNumberGenerator;
import in.laundryshop.delivery.dto.*;
import in.laundryshop.delivery.entity.DeliveryAgentEntity;
import in.laundryshop.delivery.entity.DeliveryTaskEntity;
import in.laundryshop.delivery.entity.DeliveryTaskHistoryEntity;
import in.laundryshop.delivery.repository.DeliveryAgentRepository;
import in.laundryshop.delivery.repository.DeliveryTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryAgentRepository agentRepository;
    private final DeliveryTaskRepository taskRepository;

    @Transactional
    public DeliveryTaskResponse createTask(CreateTaskRequest req) {
        String taskNum = OrderNumberGenerator.generateTaskNumber(req.getTaskType() == TaskType.PICKUP ? "PCK" : "DRP");

        DeliveryAgentEntity agent = null;
        TaskStatus initialStatus = TaskStatus.PENDING_ASSIGNMENT;

        if (req.getDeliveryAgentId() != null) {
            agent = agentRepository.findById(req.getDeliveryAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException("DeliveryAgent", "id", req.getDeliveryAgentId()));
            initialStatus = TaskStatus.ASSIGNED;
        }

        DeliveryTaskEntity task = DeliveryTaskEntity.builder()
                .taskNumber(taskNum)
                .orderId(req.getOrderId())
                .orderNumber(req.getOrderNumber())
                .taskType(req.getTaskType())
                .deliveryAgent(agent)
                .status(initialStatus)
                .customerName(req.getCustomerName())
                .customerPhone(req.getCustomerPhone())
                .addressText(req.getAddressText())
                .scheduledSlotStart(req.getScheduledSlotStart() != null ? req.getScheduledSlotStart() : Instant.now())
                .scheduledSlotEnd(req.getScheduledSlotEnd() != null ? req.getScheduledSlotEnd() : Instant.now().plusSeconds(7200))
                .build();

        DeliveryTaskHistoryEntity hist = DeliveryTaskHistoryEntity.builder()
                .task(task)
                .previousStatus(null)
                .newStatus(initialStatus)
                .remarks("Task created: " + req.getTaskType().name())
                .updatedBy("SYSTEM")
                .build();
        task.getHistory().add(hist);

        DeliveryTaskEntity saved = taskRepository.save(task);
        return toTaskResponse(saved);
    }

    @Transactional
    public DeliveryTaskResponse assignAgent(UUID taskId, AssignAgentRequest req, String operator) {
        DeliveryTaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("DeliveryTask", "id", taskId));

        DeliveryAgentEntity agent = agentRepository.findById(req.getDeliveryAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("DeliveryAgent", "id", req.getDeliveryAgentId()));

        if ("INACTIVE".equalsIgnoreCase(agent.getStatus())) {
            throw new BusinessException("Cannot assign task to an inactive delivery agent");
        }

        TaskStatus prev = task.getStatus();
        task.setDeliveryAgent(agent);
        task.setStatus(TaskStatus.ASSIGNED);

        DeliveryTaskHistoryEntity hist = DeliveryTaskHistoryEntity.builder()
                .task(task)
                .previousStatus(prev)
                .newStatus(TaskStatus.ASSIGNED)
                .remarks("Assigned to " + agent.getFullName())
                .updatedBy(operator != null ? operator : "ADMIN")
                .build();
        task.getHistory().add(hist);

        return toTaskResponse(taskRepository.save(task));
    }

    @Transactional
    public DeliveryTaskResponse updateTaskStatus(UUID taskId, UpdateTaskStatusRequest req, String operator) {
        DeliveryTaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("DeliveryTask", "id", taskId));

        TaskStatus prev = task.getStatus();
        task.setStatus(req.getTargetStatus());

        if (req.getTargetStatus() == TaskStatus.PICKED_UP || req.getTargetStatus() == TaskStatus.DELIVERED) {
            task.setActualCompletionTime(Instant.now());
        }

        DeliveryTaskHistoryEntity hist = DeliveryTaskHistoryEntity.builder()
                .task(task)
                .previousStatus(prev)
                .newStatus(req.getTargetStatus())
                .remarks(req.getRemarks())
                .updatedBy(operator != null ? operator : "AGENT")
                .build();
        task.getHistory().add(hist);

        return toTaskResponse(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<DeliveryTaskResponse> getAllTasks() {
        return taskRepository.findAll().stream().map(this::toTaskResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DeliveryTaskResponse> getTasksForAgent(UUID agentId) {
        return taskRepository.findByDeliveryAgentIdOrderByCreatedAtDesc(agentId).stream()
                .map(this::toTaskResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DeliveryAgentResponse> getAllAgents(String branchId) {
        List<DeliveryAgentEntity> list;
        if (branchId != null && !branchId.isBlank() && !"ALL".equalsIgnoreCase(branchId)) {
            list = agentRepository.findByBranchId(branchId);
        } else {
            list = agentRepository.findAll();
        }
        return list.stream().map(this::toAgentResponse).collect(Collectors.toList());
    }

    @Transactional
    public DeliveryAgentResponse createAgent(CreateDeliveryAgentRequest req) {
        if (agentRepository.findByPhone(req.getPhone()).isPresent()) {
            throw new BusinessException(
                    "Delivery agent with phone " + req.getPhone() + " already exists",
                    HttpStatus.CONFLICT,
                    "AGENT_PHONE_EXISTS");
        }

        DeliveryAgentEntity entity = DeliveryAgentEntity.builder()
                .branchId(req.getBranchId() != null ? req.getBranchId() : "BRANCH-001")
                .userId(UUID.randomUUID())
                .fullName(req.getFullName().trim())
                .phone(req.getPhone().trim())
                .vehicleNumber(req.getVehicleNumber() != null ? req.getVehicleNumber().trim().toUpperCase() : null)
                .status("ON_DUTY")
                .build();

        return toAgentResponse(agentRepository.save(entity));
    }

    @Transactional
    public DeliveryAgentResponse updateAgent(UUID id, UpdateDeliveryAgentRequest req, String operatorRoles, String operatorBranchId) {
        DeliveryAgentEntity agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DeliveryAgent", "id", id));

        boolean callerIsSuperAdmin = operatorRoles != null && operatorRoles.contains("SUPER_ADMIN");
        if (!callerIsSuperAdmin && operatorBranchId != null && !operatorBranchId.isBlank()
                && !operatorBranchId.equalsIgnoreCase(agent.getBranchId())) {
            throw new BusinessException("Branch Admin can only update delivery agents in their own branch", HttpStatus.FORBIDDEN, "FORBIDDEN");
        }

        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            agent.setFullName(req.getFullName().trim());
        }

        if (req.getPhone() != null && !req.getPhone().isBlank()) {
            String newPhone = req.getPhone().trim();
            agentRepository.findByPhone(newPhone).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new BusinessException("Delivery agent with phone " + newPhone + " already exists", HttpStatus.CONFLICT, "AGENT_PHONE_EXISTS");
                }
            });
            agent.setPhone(newPhone);
        }

        if (req.getVehicleNumber() != null) {
            String v = req.getVehicleNumber().trim();
            agent.setVehicleNumber(v.isBlank() ? null : v.toUpperCase());
        }

        if (callerIsSuperAdmin && req.getBranchId() != null && !req.getBranchId().isBlank()) {
            agent.setBranchId(req.getBranchId().trim().toUpperCase());
        }

        if (req.getStatus() != null && !req.getStatus().isBlank()) {
            agent.setStatus(req.getStatus().trim().toUpperCase());
        }

        return toAgentResponse(agentRepository.save(agent));
    }

    @Transactional
    public DeliveryAgentResponse updateAgentStatus(UUID id, String status, String operatorRoles, String operatorBranchId) {
        DeliveryAgentEntity agent = agentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DeliveryAgent", "id", id));

        boolean callerIsSuperAdmin = operatorRoles != null && operatorRoles.contains("SUPER_ADMIN");
        if (!callerIsSuperAdmin && operatorBranchId != null && !operatorBranchId.isBlank()
                && !operatorBranchId.equalsIgnoreCase(agent.getBranchId())) {
            throw new BusinessException("Branch Admin can only update delivery agents in their own branch", HttpStatus.FORBIDDEN, "FORBIDDEN");
        }

        String nextStatus = (status != null && !status.isBlank()) ? status.trim().toUpperCase() : "INACTIVE";
        agent.setStatus(nextStatus);
        return toAgentResponse(agentRepository.save(agent));
    }

    private DeliveryAgentResponse toAgentResponse(DeliveryAgentEntity a) {
        return DeliveryAgentResponse.builder()
                .id(a.getId())
                .branchId(a.getBranchId())
                .userId(a.getUserId())
                .fullName(a.getFullName())
                .phone(a.getPhone())
                .vehicleNumber(a.getVehicleNumber())
                .status(a.getStatus())
                .build();
    }

    private DeliveryTaskResponse toTaskResponse(DeliveryTaskEntity t) {
        List<TaskHistoryResponse> hist = t.getHistory().stream().map(h -> TaskHistoryResponse.builder()
                .id(h.getId())
                .previousStatus(h.getPreviousStatus())
                .newStatus(h.getNewStatus())
                .remarks(h.getRemarks())
                .updatedBy(h.getUpdatedBy())
                .createdAt(h.getCreatedAt())
                .build()).collect(Collectors.toList());

        return DeliveryTaskResponse.builder()
                .id(t.getId())
                .taskNumber(t.getTaskNumber())
                .orderId(t.getOrderId())
                .orderNumber(t.getOrderNumber())
                .taskType(t.getTaskType())
                .deliveryAgentId(t.getDeliveryAgent() != null ? t.getDeliveryAgent().getId() : null)
                .deliveryAgentName(t.getDeliveryAgent() != null ? t.getDeliveryAgent().getFullName() : "Unassigned")
                .deliveryAgentPhone(t.getDeliveryAgent() != null ? t.getDeliveryAgent().getPhone() : null)
                .status(t.getStatus())
                .customerName(t.getCustomerName())
                .customerPhone(t.getCustomerPhone())
                .addressText(t.getAddressText())
                .scheduledSlotStart(t.getScheduledSlotStart())
                .scheduledSlotEnd(t.getScheduledSlotEnd())
                .actualCompletionTime(t.getActualCompletionTime())
                .createdAt(t.getCreatedAt())
                .history(hist)
                .build();
    }
}
