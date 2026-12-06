package in.aryan.gatekeeper.management.service;

import in.aryan.gatekeeper.management.dto.responseDto.HealthResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HealthService {

     private final JdbcTemplate jdbcTemplate;

    public String getHealth() {
        String dbStatus = "dowm";
        try{
            jdbcTemplate.execute("SELECT 1");
            dbStatus = "up";
        } catch (Exception e) {
            System.out.println("Database is down: " + e.getMessage());
        }
        return dbStatus;
    }
}
