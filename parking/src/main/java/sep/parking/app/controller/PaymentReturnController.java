package sep.parking.app.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/payment")
public class PaymentReturnController {

    private final String baseUrl;

    public PaymentReturnController(@Value("${parking.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    @GetMapping("/success")
    public String success(@RequestParam String orderId) {
        return "redirect:" + baseUrl + "/payment/success?orderId=" + orderId;
    }

    @GetMapping("/failed")
    public String failed(@RequestParam String orderId) {
        return "redirect:" + baseUrl + "/payment/failed?orderId=" + orderId;
    }

    @GetMapping("/error")
    public String error(@RequestParam String orderId) {
        return "redirect:" + baseUrl + "/payment/error?orderId=" + orderId;
    }
}
