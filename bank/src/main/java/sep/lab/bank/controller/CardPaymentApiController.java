package sep.lab.bank.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sep.lab.bank.dto.*;
import sep.lab.bank.model.CardTransaction;
import sep.lab.bank.model.CardTransactionStatus;
import sep.lab.bank.service.CardPaymentService;

/**
 * REST API for PSP (requires mTLS - enforced by SecurityConfig).
 */
@RestController
@RequestMapping("/api/card-payment")
public class CardPaymentApiController {

    private final CardPaymentService service;

    public CardPaymentApiController(CardPaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CardPaymentResponse> createPayment(@Valid @RequestBody CardPaymentRequest request) {
        CardPaymentResponse response = service.createCardPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<CardTransactionInfo> getTransaction(@PathVariable String paymentId) {
        CardTransaction tx = service.getTransactionForForm(paymentId);
        return ResponseEntity.ok(new CardTransactionInfo(
                tx.getPaymentId(), tx.getAmount(), tx.getCurrency(),
                tx.getStatus().name(), tx.isExpired(), tx.isUsed()));
    }

    @PostMapping("/{paymentId}/submit")
    public ResponseEntity<CardSubmitResponse> submitCard(
            @PathVariable String paymentId,
            @RequestBody CardSubmitRequest request) {
        CardPaymentService.ProcessResult result = service.processCardForm(paymentId,
                new CardFormSubmission(request.pan(), request.securityCode(),
                        request.cardHolderName(), request.expiryMonth(), request.expiryYear()));

        if (result.transaction() != null) {
            new Thread(() -> service.sendCallbackToPsp(result.transaction())).start();
        }

        if (result.success()) {
            return ResponseEntity.ok(new CardSubmitResponse(true, null,
                    "SUCCESS", result.transaction().getGlobalTransactionId()));
        } else {
            String status = result.transaction() != null ? result.transaction().getStatus().name() : "FAILED";
            return ResponseEntity.ok(new CardSubmitResponse(false, result.error(), status, null));
        }
    }
}
