package sep.parking.psp.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sep.parking.psp.model.Transaction;
import sep.parking.psp.service.PaymentService;

/**
 * Browser returns here from bank after card form submission.
 * The bank sends the callback synchronously before redirecting,
 * so the transaction status is already updated when the browser arrives.
 */
@Controller
@RequestMapping("/return")
public class PspReturnController {

    private static final Logger log = LoggerFactory.getLogger(PspReturnController.class);

    private final PaymentService service;

    public PspReturnController(PaymentService service) {
        this.service = service;
    }

    @GetMapping("/{bankPaymentId}")
    public String handleReturn(@PathVariable String bankPaymentId, Model model) {
        try {
            Transaction tx = service.getTransactionByBankPaymentId(bankPaymentId);

            log.info("PSP return: bankPaymentId={}, status={}", bankPaymentId, tx.getStatus());

            String redirectUrl = switch (tx.getStatus()) {
                case SUCCESS -> tx.getSuccessUrl();
                case FAILED -> tx.getFailedUrl();
                default -> tx.getErrorUrl();
            };

            if (redirectUrl != null && !redirectUrl.isBlank()) {
                return "redirect:" + redirectUrl;
            }

            model.addAttribute("error", "No redirect URL configured for status: " + tx.getStatus());
            return "payment-error";
        } catch (Exception e) {
            log.error("PSP return error: bankPaymentId={}, error={}", bankPaymentId, e.getMessage());
            model.addAttribute("error", "Payment processing error");
            return "payment-error";
        }
    }
}
