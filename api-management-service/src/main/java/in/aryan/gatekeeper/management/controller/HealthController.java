package in.aryan.gatekeeper.management.controller;
import in.aryan.gatekeeper.management.dto.responseDto.HealthResponse;
import in.aryan.gatekeeper.management.service.HealthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/health")
public class HealthController {

  public final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping
    public ResponseEntity<HealthResponse> health(){

        return ResponseEntity.ok(new HealthResponse("up",healthService.getHealth(), LocalDateTime.now()));
    }

}

