package sep.parking.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sep.parking.app.model.Vehicle;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByUserIdOrderByIdAsc(Long userId);

    Optional<Vehicle> findByIdAndUserId(Long id, Long userId);
}
