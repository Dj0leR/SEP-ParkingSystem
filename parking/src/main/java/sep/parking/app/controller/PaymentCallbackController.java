package sep.parking.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sep.parking.app.dto.PaymentCallbackRequest;
import sep.parking.app.service.SessionService;

@RestController
@RequestMapping("/api/payment-callback")
public class PaymentCallbackController {

    private final SessionService sessionService;

    public PaymentCallbackController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping
    public ResponseEntity<Void> handleCallback(@RequestBody PaymentCallbackRequest request) {
        if ("SUCCESS".equals(request.status())) {
            sessionService.activateSession(request.merchantOrderId(), request.globalTransactionId());
        } else if ("FAILED".equals(request.status())) {
            sessionService.cancelSession(request.merchantOrderId());
        }
        return ResponseEntity.ok().build();
    }
}
