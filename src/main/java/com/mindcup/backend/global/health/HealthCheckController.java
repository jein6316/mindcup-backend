package com.mindcup.backend.global.health;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "Health Check API", description = "서버 헬스 체크 및 무중단 핑(Ping) 수신용 API")
@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
public class HealthCheckController {

    private final JdbcTemplate jdbcTemplate;

    @Operation(summary = "서버 + DB 상태 헬스 체크 (keep-alive 핑이 DB까지 깨워 Supabase 일시정지를 막음)")
    @GetMapping
    public ResponseEntity<Map<String, Object>> healthCheck() {
        boolean dbUp;
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            dbUp = true;
        } catch (Exception e) {
            dbUp = false;
        }
        return ResponseEntity.status(dbUp ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "status", dbUp ? "UP" : "DB_DOWN",
                "appName", "MindCup",
                "timestamp", System.currentTimeMillis()
        ));
    }
}
