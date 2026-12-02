package in.laundryshop.delivery.controller;

import in.laundryshop.common.dto.ApiResponse;
import in.laundryshop.common.exception.BusinessException;
import in.laundryshop.common.exception.ResourceNotFoundException;
import in.laundryshop.delivery.dto.*;
import in.laundryshop.delivery.service.DeliveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @GetMapping("/delivery-tasks")
    public ResponseEntity<ApiResponse<List<DeliveryTaskResponse>>> getAllTasks() {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.getAllTasks(), "Tasks retrieved"));
    }

    @PostMapping("/delivery-tasks")
    public ResponseEntity<ApiResponse<DeliveryTaskResponse>> createTask(@Valid @RequestBody CreateTaskRequest request) {
        return ResponseEntity.ok(ApiResponse.created(deliveryService.createTask(request), "Task created"));
    }

    @PatchMapping("/delivery-tasks/{id}/assign")
    public ResponseEntity<ApiResponse<DeliveryTaskResponse>> assignAgent(
            @PathVariable UUID id,
            @Valid @RequestBody AssignAgentRequest request,
            @RequestHeader(value = "X-User-Name", defaultValue = "ADMIN") String operator) {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.assignAgent(id, request, operator), "Agent assigned"));
    }

    @PatchMapping("/delivery-tasks/{id}/status")
    public ResponseEntity<ApiResponse<DeliveryTaskResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTaskStatusRequest request,
            @RequestHeader(value = "X-User-Name", defaultValue = "AGENT") String operator) {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.updateTaskStatus(id, request, operator), "Status updated"));
    }

    @GetMapping("/delivery-agents")
    public ResponseEntity<ApiResponse<List<DeliveryAgentResponse>>> getAllAgents(
            @RequestParam(required = false) String branchId) {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.getAllAgents(branchId), "Agents retrieved"));
    }

    @PostMapping("/delivery-agents")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> createAgent(
            @Valid @RequestBody CreateDeliveryAgentRequest request) {
        return ResponseEntity.ok(ApiResponse.created(deliveryService.createAgent(request), "Delivery agent onboarded successfully"));
    }

    @PutMapping("/delivery-agents/{id}")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> updateAgent(
            @PathVariable UUID id,
            @RequestBody UpdateDeliveryAgentRequest request,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String branchId) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN") && !roles.contains("ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Admins can update delivery agents"));
        }
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.updateAgent(id, request, roles, branchId), "Delivery agent updated successfully"));
    }

    @PatchMapping("/delivery-agents/{id}/status")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> updateAgentStatus(
            @PathVariable UUID id,
            @RequestParam(required = false) String status,
            @RequestBody(required = false) Map<String, String> body,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String branchId) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN") && !roles.contains("ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Admins can change delivery agent status"));
        }
        String nextStatus = status != null ? status : (body != null ? body.get("status") : "INACTIVE");
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.updateAgentStatus(id, nextStatus, roles, branchId), "Delivery agent status updated"));
    }

    @DeleteMapping("/delivery-agents/{id}")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> softDeleteAgent(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles,
            @RequestHeader(value = "X-Branch-ID", defaultValue = "") String branchId) {
        if (!roles.isBlank() && !roles.contains("SUPER_ADMIN") && !roles.contains("ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "Only Admins can soft delete delivery agents"));
        }
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.updateAgentStatus(id, "INACTIVE", roles, branchId), "Delivery agent deactivated (soft deleted)"));
    }

    @GetMapping("/delivery-tasks/agent/{agentId}")
    public ResponseEntity<ApiResponse<List<DeliveryTaskResponse>>> getTasksForAgent(@PathVariable UUID agentId) {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.getTasksForAgent(agentId), "Tasks retrieved"));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        return ResponseEntity.status(ex.getStatus())
                .body(ApiResponse.error(ex.getStatus().value(), ex.getMessage()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFoundException(ResourceNotFoundException ex) {
        return ResponseEntity.status(404)
                .body(ApiResponse.error(404, ex.getMessage()));
    }
}
