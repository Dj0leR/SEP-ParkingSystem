package sep.parking.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sep.parking.app.dto.ZoneDto;
import sep.parking.app.service.ZoneService;

import java.util.List;

@RestController
@RequestMapping("/api/zones")
public class ZoneController {

    private final ZoneService zoneService;

    public ZoneController(ZoneService zoneService) {
        this.zoneService = zoneService;
    }

    @GetMapping
    public ResponseEntity<List<ZoneDto>> listZones() {
        List<ZoneDto> zones = zoneService.listActive().stream()
                .map(ZoneDto::from)
                .toList();
        return ResponseEntity.ok(zones);
    }
}
