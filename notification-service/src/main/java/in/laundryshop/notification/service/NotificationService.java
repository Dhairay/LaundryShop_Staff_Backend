package in.laundryshop.notification.service;

import in.laundryshop.common.exception.ResourceNotFoundException;
import in.laundryshop.common.utils.PhoneValidator;
import in.laundryshop.notification.dto.*;
import in.laundryshop.notification.entity.NotificationLogEntity;
import in.laundryshop.notification.entity.NotificationTemplateEntity;
import in.laundryshop.notification.repository.NotificationLogRepository;
import in.laundryshop.notification.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationTemplateRepository templateRepository;
    private final NotificationLogRepository logRepository;

    @Transactional
    public NotificationLogResponse sendNotification(SendNotificationRequest req) {
        String phone = PhoneValidator.normalize(req.getRecipientPhone());

        NotificationTemplateEntity template = templateRepository.findById(req.getTemplateId())
                .orElseThrow(() -> new ResourceNotFoundException("NotificationTemplate", "id", req.getTemplateId()));

        // Hydrate message parameters
        String rendered = template.getContentTemplate();
        if (req.getParameters() != null) {
            for (Map.Entry<String, String> entry : req.getParameters().entrySet()) {
                rendered = rendered.replace("{{" + entry.getKey() + "}}", entry.getValue());
            }
        }

        // Simulating Meta WhatsApp Business API dispatch
        String providerMessageId = "wamid." + UUID.randomUUID().toString();
        log.info("DISPATCHED WHATSAPP MESSAGE to {} using template [{}]:\n{}", phone, template.getId(), rendered);

        NotificationLogEntity logEntity = NotificationLogEntity.builder()
                .orderId(req.getOrderId())
                .orderNumber(req.getOrderNumber())
                .recipientPhone(phone)
                .templateId(template.getId())
                .renderedMessage(rendered)
                .provider("META_WHATSAPP")
                .providerMessageId(providerMessageId)
                .status("SENT")
                .build();

        NotificationLogEntity saved = logRepository.save(logEntity);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<NotificationLogResponse> getLogsForOrder(UUID orderId) {
        return logRepository.findByOrderIdOrderByCreatedAtDesc(orderId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<NotificationLogResponse> getAllLogs() {
        return logRepository.findTop50ByOrderByCreatedAtDesc().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    private NotificationLogResponse toResponse(NotificationLogEntity l) {
        return NotificationLogResponse.builder()
                .id(l.getId())
                .orderId(l.getOrderId())
                .orderNumber(l.getOrderNumber())
                .recipientPhone(l.getRecipientPhone())
                .templateId(l.getTemplateId())
                .renderedMessage(l.getRenderedMessage())
                .provider(l.getProvider())
                .status(l.getStatus())
                .createdAt(l.getCreatedAt())
                .build();
    }
}
