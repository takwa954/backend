package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AlertService {

    private final AlertRepository alertRepo;
    private final BinRepository binRepo;
    private final BinTelemetryRepository telemetryRepo;
    private final UserRepository userRepo;

    public AlertService(AlertRepository alertRepo, BinRepository binRepo,
                        BinTelemetryRepository telemetryRepo, UserRepository userRepo) {
        this.alertRepo = alertRepo;
        this.binRepo = binRepo;
        this.telemetryRepo = telemetryRepo;
        this.userRepo = userRepo;
    }

    public AlertResponse create(AlertCreateRequest req) {
        Bin bin = binRepo.findById(req.getBinId())
                .orElseThrow(() -> new RuntimeException("Bin not found: " + req.getBinId()));

        BinTelemetry telemetry = null;
        if (req.getTelemetryId() != null) {
            telemetry = telemetryRepo.findById(req.getTelemetryId())
                    .orElseThrow(() -> new RuntimeException("Telemetry not found: " + req.getTelemetryId()));
        }

        Alert alert = new Alert();
        alert.setBin(bin);
        alert.setTelemetry(telemetry);
        alert.setAlertType(req.getAlertType());
        alert.setSeverity(req.getSeverity());
        alert.setTitle(req.getTitle());
        alert.setMessage(req.getMessage());
        alert.setResolved(false);

        return toResponse(alertRepo.save(alert));
    }

    public List<AlertResponse> getOpenAlerts() {
        return alertRepo.findByResolvedFalseOrderByCreatedAtDesc()
                .stream().map(this::toResponse).toList();
    }

    public List<AlertResponse> getAlertsByBin(Long binId, boolean onlyOpen) {
        var list = onlyOpen
                ? alertRepo.findByBinIdAndResolvedFalseOrderByCreatedAtDesc(binId)
                : alertRepo.findByBinIdOrderByCreatedAtDesc(binId);
        return list.stream().map(this::toResponse).toList();
    }

    public AlertResponse resolve(Long alertId, Long resolvedByUserId) {
        Alert alert = alertRepo.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found: " + alertId));

        User user = userRepo.findById(resolvedByUserId)
                .orElseThrow(() -> new RuntimeException("User not found: " + resolvedByUserId));

        alert.setResolved(true);
        alert.setResolvedAt(Instant.now());
        alert.setResolvedBy(user);

        return toResponse(alertRepo.save(alert));
    }

    private AlertResponse toResponse(Alert a) {
        AlertResponse res = new AlertResponse();
        res.setId(a.getId());
        res.setBinId(a.getBin().getId());
        res.setBinCode(a.getBin().getBinCode());
        res.setTelemetryId(a.getTelemetry() != null ? a.getTelemetry().getId() : null);
        res.setAlertType(a.getAlertType());
        res.setSeverity(a.getSeverity());
        res.setTitle(a.getTitle());
        res.setMessage(a.getMessage());
        res.setCreatedAt(a.getCreatedAt());
        res.setResolved(a.isResolved());
        res.setResolvedAt(a.getResolvedAt());
        res.setResolvedByUserId(a.getResolvedBy() != null ? a.getResolvedBy().getId() : null);
        return res;
    }
}