package sep.parking.psp.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sep.parking.psp.dto.PaymentInitRequest;
import sep.parking.psp.dto.PaymentInitResponse;
import sep.parking.psp.service.PaymentService;

/**
 * REST API for merchants (parking system) to initialize payments.
 * Step 1 from spec: receives Table 1 parameters.
 */
@RestController
@RequestMapping("/api/payment")
public class PaymentApiController {

    private final PaymentService service;

    public PaymentApiController(PaymentService service) {
        this.service = service;
    }

    @PostMapping("/initialize")
    public ResponseEntity<PaymentInitResponse> initialize(@Valid @RequestBody PaymentInitRequest request) {
        PaymentInitResponse response = service.initializePayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
