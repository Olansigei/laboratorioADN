package com.laboratorioadn.api.controller;

import com.laboratorioadn.api.dto.ActividadResponse;
import com.laboratorioadn.api.dto.DashboardResumenResponse;
import com.laboratorioadn.api.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/resumen")
    public ResponseEntity<DashboardResumenResponse> resumen() {
        return ResponseEntity.ok(dashboardService.obtenerResumen());
    }

    @GetMapping("/actividad-reciente")
    public ResponseEntity<List<ActividadResponse>> actividadReciente(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(dashboardService.obtenerActividadReciente(limit));
    }
}