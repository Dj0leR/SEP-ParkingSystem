package sep.parking.app.dto;

public record AuthResponse(
    String token,
    String email,
    String firstName,
    String lastName
) {}
