package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.service.AlertService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @PostMapping
    public AlertResponse create(@RequestBody AlertCreateRequest req) {
        return alertService.create(req);
    }

    // all open alerts
    @GetMapping("/open")
    public List<AlertResponse> openAlerts() {
        return alertService.getOpenAlerts();
    }

    // alerts by bin
    @GetMapping("/bins/{binId}")
    public List<AlertResponse> byBin(
            @PathVariable Long binId,
            @RequestParam(defaultValue = "false") boolean onlyOpen
    ) {
        return alertService.getAlertsByBin(binId, onlyOpen);
    }

    // resolve
    @PatchMapping("/{alertId}/resolve")
    public AlertResponse resolve(
            @PathVariable Long alertId,
            @RequestBody AlertResolveRequest req
    ) {
        return alertService.resolve(alertId, req.getResolvedByUserId());
    }
}