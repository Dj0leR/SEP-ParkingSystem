package sep.parking.psp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sep.parking.psp.model.Transaction;
import sep.parking.psp.model.TransactionStatus;
import sep.parking.psp.service.PaymentService;

/**
 * Thymeleaf controller for PSP's payment method selection page.
 * User is redirected here from the merchant (parking system).
 */
@Controller
@RequestMapping("/pay")
public class PaymentPageController {

    private final PaymentService service;

    public PaymentPageController(PaymentService service) {
        this.service = service;
    }

    @GetMapping("/{transactionId}")
    public String showPaymentMethods(@PathVariable Long transactionId, Model model) {
        Transaction tx = service.getTransaction(transactionId);

        if (tx.getStatus() != TransactionStatus.CREATED) {
            model.addAttribute("error", "This payment has already been processed.");
            return "payment-error";
        }

        model.addAttribute("transactionId", transactionId);
        model.addAttribute("merchantName", tx.getMerchant().getName());
        model.addAttribute("amount", tx.getAmount());
        model.addAttribute("currency", tx.getCurrency());
        return "payment-methods";
    }

    @PostMapping("/{transactionId}/card")
    public String selectCardPayment(@PathVariable Long transactionId, Model model) {
        try {
            Transaction tx = service.processCardPayment(transactionId);
            // Redirect to bank's payment URL
            return "redirect:" + tx.getBankPaymentUrl();
        } catch (Exception e) {
            model.addAttribute("error", "Failed to process card payment: " + e.getMessage());
            return "payment-error";
        }
    }
}
