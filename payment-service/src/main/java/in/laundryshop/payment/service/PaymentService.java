package in.laundryshop.payment.service;

import in.laundryshop.common.enums.PaymentMethod;
import in.laundryshop.common.enums.PaymentStatus;
import in.laundryshop.common.exception.BusinessException;
import in.laundryshop.common.exception.ResourceNotFoundException;
import in.laundryshop.payment.dto.*;
import in.laundryshop.payment.entity.PaymentRecordEntity;
import in.laundryshop.payment.entity.PaymentTransactionEntity;
import in.laundryshop.payment.provider.PaymentProvider;
import in.laundryshop.payment.provider.RazorpayPaymentProviderImpl;
import in.laundryshop.payment.repository.PaymentRecordRepository;
import in.laundryshop.payment.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRecordRepository recordRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final RazorpayPaymentProviderImpl razorpayProvider;

    @Transactional
    public PaymentRecordResponse generatePaymentLink(CreatePaymentLinkRequest req) {
        String idemKey = req.getIdempotencyKey() != null ? req.getIdempotencyKey() : "LINK_" + req.getOrderId();

        // Idempotency check: return existing if already generated
        return recordRepository.findByIdempotencyKey(idemKey)
                .map(this::toResponse)
                .orElseGet(() -> {
                    PaymentProvider.PaymentLinkResult linkResult = razorpayProvider.createPaymentLink(req);

                    PaymentRecordEntity record = PaymentRecordEntity.builder()
                            .orderId(req.getOrderId())
                            .orderNumber(req.getOrderNumber())
                            .amount(req.getAmount())
                            .currency("INR")
                            .provider(razorpayProvider.getProviderName())
                            .gatewayPaymentLinkId(linkResult.linkId())
                            .gatewayPaymentLinkUrl(linkResult.linkUrl())
                            .status(PaymentStatus.PENDING)
                            .paymentMethod(PaymentMethod.ONLINE_GATEWAY)
                            .idempotencyKey(idemKey)
                            .build();

                    PaymentRecordEntity saved = recordRepository.save(record);
                    return toResponse(saved);
                });
    }

    @Transactional
    public PaymentRecordResponse recordOfflinePayment(RecordOfflinePaymentRequest req) {
        String idemKey = "OFFLINE_" + req.getOrderId() + "_" + System.currentTimeMillis();

        PaymentRecordEntity record = PaymentRecordEntity.builder()
                .orderId(req.getOrderId())
                .orderNumber(req.getOrderNumber())
                .amount(req.getAmount())
                .currency("INR")
                .provider("MANUAL_POS")
                .gatewayPaymentLinkId(req.getOfflineRefNumber() != null ? req.getOfflineRefNumber() : "CASH_" + UUID.randomUUID())
                .gatewayPaymentLinkUrl("POS_COUNTER")
                .status(PaymentStatus.PAID)
                .paymentMethod(req.getPaymentMethod())
                .idempotencyKey(idemKey)
                .build();

        PaymentTransactionEntity txn = PaymentTransactionEntity.builder()
                .paymentRecord(record)
                .gatewayTransactionId(record.getGatewayPaymentLinkId())
                .rawWebhookPayload("OFFLINE_RECORDED_BY_STAFF")
                .signatureVerified(true)
                .eventTimestamp(Instant.now())
                .build();
        record.getTransactions().add(txn);

        PaymentRecordEntity saved = recordRepository.save(record);
        return toResponse(saved);
    }

    @Transactional
    public boolean processWebhook(String rawBody, String signature, String linkId, String transactionId) {
        // 1. Signature Verification
        boolean isValid = razorpayProvider.verifySignature(rawBody, signature);
        if (!isValid) {
            log.warn("Invalid webhook signature received from Payment Gateway!");
            throw new BusinessException("Signature verification failed", HttpStatus.BAD_REQUEST, "INVALID_SIGNATURE");
        }

        // 2. Idempotency Check on gateway transaction ID
        if (transactionRepository.findByGatewayTransactionId(transactionId).isPresent()) {
            log.info("Transaction {} already processed. Ignoring duplicate webhook safely.", transactionId);
            return true;
        }

        // 3. Match Payment Record
        PaymentRecordEntity record = recordRepository.findByGatewayPaymentLinkId(linkId)
                .orElseThrow(() -> new ResourceNotFoundException("PaymentRecord", "gatewayPaymentLinkId", linkId));

        record.setStatus(PaymentStatus.PAID);

        PaymentTransactionEntity txn = PaymentTransactionEntity.builder()
                .paymentRecord(record)
                .gatewayTransactionId(transactionId)
                .rawWebhookPayload(rawBody)
                .signatureVerified(true)
                .eventTimestamp(Instant.now())
                .build();
        record.getTransactions().add(txn);

        recordRepository.save(record);
        log.info("Payment successfully verified and settled for Order {}. Txn: {}", record.getOrderNumber(), transactionId);
        return true;
    }

    @Transactional(readOnly = true)
    public List<PaymentRecordResponse> getPaymentsForOrder(UUID orderId) {
        return recordRepository.findByOrderId(orderId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PaymentRecordResponse> getAllPayments() {
        return recordRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    private PaymentRecordResponse toResponse(PaymentRecordEntity r) {
        return PaymentRecordResponse.builder()
                .id(r.getId())
                .orderId(r.getOrderId())
                .orderNumber(r.getOrderNumber())
                .amount(r.getAmount())
                .currency(r.getCurrency())
                .provider(r.getProvider())
                .gatewayPaymentLinkId(r.getGatewayPaymentLinkId())
                .gatewayPaymentLinkUrl(r.getGatewayPaymentLinkUrl())
                .status(r.getStatus())
                .paymentMethod(r.getPaymentMethod())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
