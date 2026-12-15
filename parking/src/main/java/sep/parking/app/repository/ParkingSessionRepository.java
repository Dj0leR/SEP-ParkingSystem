package sep.parking.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sep.parking.app.model.ParkingSession;
import sep.parking.app.model.SessionStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ParkingSessionRepository extends JpaRepository<ParkingSession, Long> {

    List<ParkingSession> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<ParkingSession> findByMerchantOrderId(String merchantOrderId);

    List<ParkingSession> findByUserIdAndStatus(Long userId, SessionStatus status);

    boolean existsByVehicleIdAndStatusIn(Long vehicleId, List<SessionStatus> statuses);

    List<ParkingSession> findByStatusAndEndTimeBefore(SessionStatus status, OffsetDateTime time);

    List<ParkingSession> findByStatusAndCreatedAtBefore(SessionStatus status, OffsetDateTime time);
}
