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

    public CardFormController(CardPaymentService service) {
        this.service = service;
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
            // Send callback to PSP (async in background)
            CardTransaction tx = result.transaction();
            new Thread(() -> service.sendCallbackToPsp(tx)).start();

            // Extract PSP return URL from the payment URL pattern
            // PSP return URL format: replace /pay/ with /return/ and use the stan-based lookup
            // The PSP return URL is communicated via the callback, so redirect to a known PSP endpoint
            String pspReturnUrl = derivePspReturnUrl(tx);
            return "redirect:" + pspReturnUrl;
        }

        model.addAttribute("error", result.error());
        return "payment-error";
    }

    /**
     * Derive PSP return URL. The PSP's base URL is extracted from the callback URL.
     * callback: http://psp:8000/api/bank-callback -> return: http://psp:8000/return/{paymentId}
     */
    private String derivePspReturnUrl(CardTransaction tx) {
        String callbackUrl = tx.getPspCallbackUrl();
        // Extract base URL (everything before /api/)
        int apiIndex = callbackUrl.indexOf("/api/");
        String pspBaseUrl = apiIndex > 0 ? callbackUrl.substring(0, apiIndex) : "http://localhost:8000";
        return pspBaseUrl + "/return/" + tx.getPaymentId();
    }
}
