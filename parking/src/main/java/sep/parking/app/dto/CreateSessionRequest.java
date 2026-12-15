package sep.parking.app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateSessionRequest(
    @NotNull Long vehicleId,
    @NotNull Long zoneId,
    @NotNull @Min(1) Integer durationMinutes
) {}
