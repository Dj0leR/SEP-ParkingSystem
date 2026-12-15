package sep.parking.app.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sep.parking.app.model.ParkingSession;
import sep.parking.app.model.SessionStatus;
import sep.parking.app.repository.ParkingSessionRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Component
public class SessionExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(SessionExpiryScheduler.class);

    private static final int PENDING_PAYMENT_TIMEOUT_MINUTES = 15;

    private final ParkingSessionRepository sessionRepository;

    public SessionExpiryScheduler(ParkingSessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @Scheduled(fixedDelay = 30000, initialDelay = 10000)
    @Transactional
    public void expireSessions() {
        // Expire ACTIVE sessions whose end time has passed
        List<ParkingSession> expired = sessionRepository
                .findByStatusAndEndTimeBefore(SessionStatus.ACTIVE, OffsetDateTime.now());

        for (ParkingSession session : expired) {
            session.setStatus(SessionStatus.EXPIRED);
            log.info("Session expired: id={}, vehicle={}", session.getId(), session.getVehicle().getLicensePlate());
        }
        if (!expired.isEmpty()) {
            sessionRepository.saveAll(expired);
        }

        // Cancel PENDING_PAYMENT sessions older than 15 minutes
        List<ParkingSession> stale = sessionRepository
                .findByStatusAndCreatedAtBefore(SessionStatus.PENDING_PAYMENT,
                        OffsetDateTime.now().minusMinutes(PENDING_PAYMENT_TIMEOUT_MINUTES));

        for (ParkingSession session : stale) {
            session.setStatus(SessionStatus.CANCELLED);
            log.info("Pending session cancelled (timeout): id={}, vehicle={}",
                    session.getId(), session.getVehicle().getLicensePlate());
        }
        if (!stale.isEmpty()) {
            sessionRepository.saveAll(stale);
        }
    }
}
