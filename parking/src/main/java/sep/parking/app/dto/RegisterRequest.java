package sep.parking.app.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
    @NotBlank String email,
    @NotBlank String password,
    String firstName,
    String lastName
) {}
