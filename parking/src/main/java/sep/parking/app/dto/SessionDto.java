package sep.parking.app.dto;

import sep.parking.app.model.ParkingSession;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record SessionDto(
    Long id,
    Long vehicleId,
    String licensePlate,
    Long zoneId,
    String zoneName,
    String status,
    int durationMinutes,
    BigDecimal totalPrice,
    String currency,
    OffsetDateTime startTime,
    OffsetDateTime endTime,
    String merchantOrderId,
    String globalTransactionId,
    OffsetDateTime createdAt
) {
    public static SessionDto from(ParkingSession s) {
        return new SessionDto(
            s.getId(),
            s.getVehicle().getId(),
            s.getVehicle().getLicensePlate(),
            s.getZone().getId(),
            s.getZone().getName(),
            s.getStatus().name(),
            s.getDurationMinutes(),
            s.getTotalPrice(),
            s.getCurrency(),
            s.getStartTime(),
            s.getEndTime(),
            s.getMerchantOrderId(),
            s.getGlobalTransactionId(),
            s.getCreatedAt()
        );
    }
}
