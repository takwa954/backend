package com.example.demo.service;

import com.example.demo.entity.Bin;
import com.example.demo.entity.BinTelemetry;
import com.example.demo.repository.BinRepository;
import com.example.demo.repository.BinTelemetryRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class TelemetryService {

    private final BinRepository binRepository;
    private final BinTelemetryRepository telemetryRepository;
    private final AnomalyDetectionService anomalyDetectionService;

    public TelemetryService(BinRepository binRepository,
                            BinTelemetryRepository telemetryRepository,
                            AnomalyDetectionService anomalyDetectionService) {
        this.binRepository = binRepository;
        this.telemetryRepository = telemetryRepository;
        this.anomalyDetectionService = anomalyDetectionService;
    }

    @Transactional
    public BinTelemetry saveTelemetry(String binCode,
                                     short fillLevel,
                                     Short batteryLevel,
                                     BigDecimal weightKg,
                                     String status,
                                     String source) {

        // 1) نجيب bin
        Bin bin = binRepository.findByBinCode(binCode)
                .orElseThrow(() -> new RuntimeException("Bin not found: " + binCode));

        // 2) نعمل telemetry entity
        BinTelemetry telemetry = new BinTelemetry();
        telemetry.setBin(bin);
        telemetry.setTimestamp(Instant.now());
        telemetry.setFillLevel(fillLevel);

        if (batteryLevel != null) {
            telemetry.setBatteryLevel(batteryLevel.shortValue());
        }

        if (weightKg != null) {
            telemetry.setWeightKg(weightKg);
        }

        telemetry.setStatus(status);
        telemetry.setSource(source);

        // 3) save في DB
        BinTelemetry saved = telemetryRepository.save(telemetry);

        // ✅ 4) Evaluate anomalies + persist
        anomalyDetectionService.evaluateAndPersist(bin, saved);

        System.out.println("✅ Telemetry saved + anomalies evaluated for bin: " + binCode);

        return saved;
    }
}