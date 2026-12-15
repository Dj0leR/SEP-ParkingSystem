package sep.lab.bank.dto;


import java.math.BigDecimal;
import java.util.List;

public record PaymentListDto(
        int count,
        BigDecimal total,
        List<PaymentDto> payments
) {
}
