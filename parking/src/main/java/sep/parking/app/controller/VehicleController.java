package sep.parking.app.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import sep.parking.app.dto.CreateVehicleRequest;
import sep.parking.app.dto.VehicleDto;
import sep.parking.app.model.User;
import sep.parking.app.service.UserService;
import sep.parking.app.service.VehicleService;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;
    private final UserService userService;

    public VehicleController(VehicleService vehicleService, UserService userService) {
        this.vehicleService = vehicleService;
        this.userService = userService;
    }

    private Long getCurrentUserId() {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return user.getId();
    }

    @GetMapping
    public ResponseEntity<List<VehicleDto>> listVehicles() {
        List<VehicleDto> vehicles = vehicleService.listByUser(getCurrentUserId()).stream()
                .map(VehicleDto::from)
                .toList();
        return ResponseEntity.ok(vehicles);
    }

    @PostMapping
    public ResponseEntity<VehicleDto> addVehicle(@Valid @RequestBody CreateVehicleRequest request) {
        var vehicle = vehicleService.addVehicle(getCurrentUserId(), request.licensePlate());
        return ResponseEntity.ok(VehicleDto.from(vehicle));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable Long id) {
        vehicleService.deleteVehicle(getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
