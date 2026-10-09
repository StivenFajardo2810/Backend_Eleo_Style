package com.eleostyle.api.common.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping({ "/api/health", "/health" })
@Tag(name = "Health", description = "Verificación de estado del servicio")
public class HealthController {

    @GetMapping
    @Operation(summary = "Comprobar estado del servicio", description = "Retorna el estado operativo actual de la API")
    public ResponseEntity<Map<String, Object>> checkHealth() {
        Map<String, Object> response = new HashMap<>();
        System.out.println("Estado del servicio: UP");
        response.put("status", "UP");
        response.put("application", "Backend Eleo Style");
        response.put("timestamp", LocalDateTime.now());
        response.put("version", "1.0.0");
        return ResponseEntity.ok(response);
    }
}
