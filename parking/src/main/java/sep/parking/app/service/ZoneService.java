package sep.parking.app.service;

import org.springframework.stereotype.Service;
import sep.parking.app.model.ParkingZone;
import sep.parking.app.repository.ParkingZoneRepository;

import java.util.List;
import java.util.Optional;

@Service
public class ZoneService {

    private final ParkingZoneRepository parkingZoneRepository;

    public ZoneService(ParkingZoneRepository parkingZoneRepository) {
        this.parkingZoneRepository = parkingZoneRepository;
    }

    public List<ParkingZone> listActive() {
        return parkingZoneRepository.findByActiveTrueOrderByCodeAsc();
    }

    public Optional<ParkingZone> findById(Long id) {
        return parkingZoneRepository.findById(id);
    }
}
