package sep.parking.psp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sep.parking.psp.dto.BankCallbackRequest;
import sep.parking.psp.service.PaymentService;

/**
 * Receives payment result callback from the bank.
 * Step 6: Bank sends STAN, status, GLOBAL_TRANSACTION_ID, ACQUIRER_TIMESTAMP.
 */
@RestController
@RequestMapping("/api/bank-callback")
public class BankCallbackController {

    private final PaymentService service;

    public BankCallbackController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Void> handleCallback(@RequestBody BankCallbackRequest request) {
        service.handleBankCallback(request);
        return ResponseEntity.ok().build();
    }
}
