package sep.lab.bank.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sep.lab.bank.dto.CardFormSubmission;
import sep.lab.bank.model.CardTransaction;
import sep.lab.bank.service.CardPaymentService;

/**
 * Thymeleaf controller for the bank's card payment form.
 * Accessible without mTLS (browser access).
 * Steps 4-5: User enters card data, bank validates and processes payment.
 */
@Controller
@RequestMapping("/pay")
public class CardFormController {

    private final CardPaymentService service;
    private final String pspReturnBaseUrl;

    public CardFormController(CardPaymentService service,
                              @org.springframework.beans.factory.annotation.Value("${bank.psp-return-base-url}") String pspReturnBaseUrl) {
        this.service = service;
        this.pspReturnBaseUrl = pspReturnBaseUrl;
    }

    @GetMapping("/{paymentId}")
    public String showCardForm(@PathVariable String paymentId, Model model) {
        try {
            CardTransaction tx = service.getTransactionForForm(paymentId);
            model.addAttribute("paymentId", paymentId);
            model.addAttribute("amount", tx.getAmount());
            model.addAttribute("currency", tx.getCurrency());
            model.addAttribute("merchantId", tx.getMerchantId());
            return "card-form";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "payment-error";
        }
    }

    @PostMapping("/{paymentId}")
    public String processCardForm(@PathVariable String paymentId,
                                  @ModelAttribute CardFormSubmission form,
                                  Model model) {
        CardPaymentService.ProcessResult result = service.processCardForm(paymentId, form);

        if (!result.success() && result.transaction() == null) {
            // Validation error that doesn't consume the payment attempt (e.g., Luhn fail)
            // Re-show form with error
            try {
                CardTransaction tx = service.getTransactionForForm(paymentId);
                model.addAttribute("paymentId", paymentId);
                model.addAttribute("amount", tx.getAmount());
                model.addAttribute("currency", tx.getCurrency());
                model.addAttribute("merchantId", tx.getMerchantId());
                model.addAttribute("error", result.error());
                model.addAttribute("form", form);
                return "card-form";
            } catch (Exception e) {
                model.addAttribute("error", result.error());
                return "payment-error";
            }
        }

        if (result.transaction() != null) {
            CardTransaction tx = result.transaction();
            // Send callback to PSP synchronously before redirecting
            service.sendCallbackToPsp(tx);

            String pspReturnUrl = derivePspReturnUrl(tx);
            return "redirect:" + pspReturnUrl;
        }

        model.addAttribute("error", result.error());
        return "payment-error";
    }

    private String derivePspReturnUrl(CardTransaction tx) {
        return pspReturnBaseUrl + "/return/" + tx.getPaymentId();
    }
}
