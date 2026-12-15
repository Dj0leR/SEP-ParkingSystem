package sep.parking.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sep.parking.app.model.ParkingZone;

import java.util.List;

public interface ParkingZoneRepository extends JpaRepository<ParkingZone, Long> {

    List<ParkingZone> findByActiveTrueOrderByCodeAsc();
}
