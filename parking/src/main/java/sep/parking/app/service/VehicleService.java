package sep.parking.app.service;

import org.springframework.stereotype.Service;
import sep.parking.app.model.SessionStatus;
import sep.parking.app.model.User;
import sep.parking.app.model.Vehicle;
import sep.parking.app.repository.ParkingSessionRepository;
import sep.parking.app.repository.UserRepository;
import sep.parking.app.repository.VehicleRepository;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final ParkingSessionRepository sessionRepository;

    public VehicleService(VehicleRepository vehicleRepository, UserRepository userRepository,
                          ParkingSessionRepository sessionRepository) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
    }

    public List<Vehicle> listByUser(Long userId) {
        return vehicleRepository.findByUserIdOrderByIdAsc(userId);
    }

    public Vehicle addVehicle(Long userId, String licensePlate) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Vehicle vehicle = new Vehicle();
        vehicle.setUser(user);
        vehicle.setLicensePlate(licensePlate);
        return vehicleRepository.save(vehicle);
    }

    public void deleteVehicle(Long userId, Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findByIdAndUserId(vehicleId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found or not owned by user"));

        boolean hasActiveSessions = sessionRepository.existsByVehicleIdAndStatusIn(
                vehicleId, List.of(SessionStatus.ACTIVE, SessionStatus.PENDING_PAYMENT));
        if (hasActiveSessions) {
            throw new IllegalArgumentException(
                    "Cannot delete vehicle with active or pending parking sessions");
        }

        vehicleRepository.delete(vehicle);
    }
}
