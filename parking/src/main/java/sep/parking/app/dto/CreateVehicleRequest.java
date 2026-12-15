package sep.parking.app.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateVehicleRequest(
    @NotBlank String licensePlate
) {}
