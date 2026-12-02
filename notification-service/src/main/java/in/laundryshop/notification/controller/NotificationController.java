package in.laundryshop.notification.controller;

import in.laundryshop.common.dto.ApiResponse;
import in.laundryshop.notification.dto.*;
import in.laundryshop.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<NotificationLogResponse>> sendNotification(
            @Valid @RequestBody SendNotificationRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(notificationService.sendNotification(request), "Notification dispatched"));
    }

    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<List<NotificationLogResponse>>> getAllLogs() {
        return ResponseEntity.ok(ApiResponse.ok(notificationService.getAllLogs(), "Notification logs"));
    }

    @GetMapping("/logs/order/{orderId}")
    public ResponseEntity<ApiResponse<List<NotificationLogResponse>>> getLogsForOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(ApiResponse.ok(notificationService.getLogsForOrder(orderId), "Notification logs for order"));
    }
}
