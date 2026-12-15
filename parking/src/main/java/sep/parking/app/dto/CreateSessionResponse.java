package sep.parking.app.dto;

import java.math.BigDecimal;

public record CreateSessionResponse(
    Long sessionId,
    BigDecimal totalPrice,
    String currency,
    String paymentUrl
) {}
