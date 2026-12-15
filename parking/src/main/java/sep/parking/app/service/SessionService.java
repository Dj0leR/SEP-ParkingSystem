package sep.parking.app.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sep.parking.app.client.PspClient;
import sep.parking.app.dto.CreateSessionRequest;
import sep.parking.app.dto.CreateSessionResponse;
import sep.parking.app.model.*;
import sep.parking.app.repository.ParkingSessionRepository;
import sep.parking.app.repository.VehicleRepository;
import sep.parking.app.repository.ParkingZoneRepository;
import sep.parking.app.repository.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class SessionService {

    private final ParkingSessionRepository sessionRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingZoneRepository zoneRepository;
    private final UserRepository userRepository;
    private final PspClient pspClient;

    public SessionService(ParkingSessionRepository sessionRepository,
                          VehicleRepository vehicleRepository,
                          ParkingZoneRepository zoneRepository,
                          UserRepository userRepository,
                          PspClient pspClient) {
        this.sessionRepository = sessionRepository;
        this.vehicleRepository = vehicleRepository;
        this.zoneRepository = zoneRepository;
        this.userRepository = userRepository;
        this.pspClient = pspClient;
    }

    @Transactional
    public CreateSessionResponse createSession(Long userId, CreateSessionRequest request) {
        Vehicle vehicle = vehicleRepository.findByIdAndUserId(request.vehicleId(), userId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found or not owned by user"));

        ParkingZone zone = zoneRepository.findById(request.zoneId())
                .orElseThrow(() -> new IllegalArgumentException("Parking zone not found"));

        // Check if vehicle already has an active or pending session
        boolean hasActiveSession = sessionRepository.existsByVehicleIdAndStatusIn(
                vehicle.getId(), List.of(SessionStatus.ACTIVE, SessionStatus.PENDING_PAYMENT));
        if (hasActiveSession) {
            throw new IllegalArgumentException(
                    "Vehicle " + vehicle.getLicensePlate() + " already has an active or pending parking session");
        }

        int duration = request.durationMinutes();
        if (duration < zone.getMinDurationMinutes() || duration > zone.getMaxDurationMinutes()) {
            throw new IllegalArgumentException(
                    "Duration must be between " + zone.getMinDurationMinutes() +
                    " and " + zone.getMaxDurationMinutes() + " minutes");
        }

        BigDecimal hours = BigDecimal.valueOf(duration)
                .divide(BigDecimal.valueOf(60), 10, RoundingMode.HALF_UP);
        BigDecimal totalPrice = hours.multiply(zone.getPricePerHour())
                .setScale(2, RoundingMode.CEILING);

        String merchantOrderId = UUID.randomUUID().toString();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        ParkingSession session = new ParkingSession();
        session.setUser(user);
        session.setVehicle(vehicle);
        session.setZone(zone);
        session.setStatus(SessionStatus.PENDING_PAYMENT);
        session.setDurationMinutes(duration);
        session.setTotalPrice(totalPrice);
        session.setCurrency(zone.getCurrency());
        session.setMerchantOrderId(merchantOrderId);
        sessionRepository.save(session);

        String paymentUrl = pspClient.initializePayment(
                totalPrice, zone.getCurrency(), merchantOrderId);

        return new CreateSessionResponse(
                session.getId(), totalPrice, zone.getCurrency(), paymentUrl);
    }

    @Transactional
    public void activateSession(String merchantOrderId, String globalTransactionId) {
        ParkingSession session = sessionRepository.findByMerchantOrderId(merchantOrderId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        session.setStatus(SessionStatus.ACTIVE);
        session.setStartTime(OffsetDateTime.now());
        session.setEndTime(OffsetDateTime.now().plusMinutes(session.getDurationMinutes()));
        session.setGlobalTransactionId(globalTransactionId);
        sessionRepository.save(session);
    }

    @Transactional
    public void cancelSession(String merchantOrderId) {
        ParkingSession session = sessionRepository.findByMerchantOrderId(merchantOrderId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        session.setStatus(SessionStatus.CANCELLED);
        sessionRepository.save(session);
    }

    @Transactional
    public CreateSessionResponse retryPayment(Long userId, Long sessionId) {
        ParkingSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!session.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Session not owned by user");
        }

        if (session.getStatus() != SessionStatus.PENDING_PAYMENT) {
            throw new IllegalArgumentException("Session is not awaiting payment");
        }

        // Check if session has been pending too long (15 min)
        if (session.getCreatedAt().plusMinutes(15).isBefore(OffsetDateTime.now())) {
            session.setStatus(SessionStatus.CANCELLED);
            sessionRepository.save(session);
            throw new IllegalArgumentException("Payment window has expired. Please create a new session.");
        }

        // Generate a new merchantOrderId for the retry
        String newMerchantOrderId = UUID.randomUUID().toString();
        session.setMerchantOrderId(newMerchantOrderId);
        sessionRepository.save(session);

        String paymentUrl = pspClient.initializePayment(
                session.getTotalPrice(), session.getCurrency(), newMerchantOrderId);

        return new CreateSessionResponse(
                session.getId(), session.getTotalPrice(), session.getCurrency(), paymentUrl);
    }

    public List<ParkingSession> listByUser(Long userId) {
        return sessionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<ParkingSession> listActiveByUser(Long userId) {
        return sessionRepository.findByUserIdAndStatus(userId, SessionStatus.ACTIVE);
    }
}
