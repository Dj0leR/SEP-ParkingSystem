package sep.parking.app.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import sep.parking.app.dto.CreateSessionRequest;
import sep.parking.app.dto.CreateSessionResponse;
import sep.parking.app.dto.SessionDto;
import sep.parking.app.model.User;
import sep.parking.app.service.SessionService;
import sep.parking.app.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService sessionService;
    private final UserService userService;

    public SessionController(SessionService sessionService, UserService userService) {
        this.sessionService = sessionService;
        this.userService = userService;
    }

    private Long getCurrentUserId() {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return user.getId();
    }

    @GetMapping
    public ResponseEntity<List<SessionDto>> listSessions() {
        List<SessionDto> sessions = sessionService.listByUser(getCurrentUserId()).stream()
                .map(SessionDto::from)
                .toList();
        return ResponseEntity.ok(sessions);
    }

    @GetMapping("/active")
    public ResponseEntity<List<SessionDto>> listActiveSessions() {
        List<SessionDto> sessions = sessionService.listActiveByUser(getCurrentUserId()).stream()
                .map(SessionDto::from)
                .toList();
        return ResponseEntity.ok(sessions);
    }

    @PostMapping
    public ResponseEntity<CreateSessionResponse> createSession(
            @Valid @RequestBody CreateSessionRequest request) {
        CreateSessionResponse response = sessionService.createSession(getCurrentUserId(), request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{sessionId}/retry-payment")
    public ResponseEntity<CreateSessionResponse> retryPayment(@PathVariable Long sessionId) {
        CreateSessionResponse response = sessionService.retryPayment(getCurrentUserId(), sessionId);
        return ResponseEntity.ok(response);
    }
}
