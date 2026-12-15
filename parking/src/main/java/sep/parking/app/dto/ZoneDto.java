package sep.parking.app.dto;

import sep.parking.app.model.ParkingZone;

import java.math.BigDecimal;

public record ZoneDto(
    Long id,
    String name,
    String code,
    BigDecimal pricePerHour,
    String currency,
    int minDurationMinutes,
    int maxDurationMinutes,
    boolean extensionAllowed
) {
    public static ZoneDto from(ParkingZone z) {
        return new ZoneDto(
            z.getId(), z.getName(), z.getCode(), z.getPricePerHour(),
            z.getCurrency(), z.getMinDurationMinutes(), z.getMaxDurationMinutes(),
            z.isExtensionAllowed()
        );
    }
}
