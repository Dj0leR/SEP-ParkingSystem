package sep.parking.app.dto;

import sep.parking.app.model.Vehicle;

import java.time.OffsetDateTime;

public record VehicleDto(
    Long id,
    String licensePlate,
    OffsetDateTime createdAt
) {
    public static VehicleDto from(Vehicle v) {
        return new VehicleDto(v.getId(), v.getLicensePlate(), v.getCreatedAt());
    }
}
