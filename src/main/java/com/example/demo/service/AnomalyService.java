package com.example.demo.service;

import com.example.demo.dto.AnomalyDto;
import com.example.demo.dto.CloseAnomalyRequest;
import com.example.demo.entity.Anomaly;
import com.example.demo.repository.AnomalyRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AnomalyService {

    private final AnomalyRepository anomalyRepository;

    public AnomalyService(AnomalyRepository anomalyRepository) {
        this.anomalyRepository = anomalyRepository;
    }

    public List<AnomalyDto> getByBin(Long binId) {
        return anomalyRepository.findByBinIdOrderByDetectedAtDesc(binId)
                .stream().map(this::toDto).toList();
    }

    public List<AnomalyDto> getActiveByBin(Long binId) {
        return anomalyRepository.findByActiveTrueAndBinId(binId)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public AnomalyDto close(Long anomalyId, CloseAnomalyRequest req) {
        Anomaly a = anomalyRepository.findById(anomalyId)
                .orElseThrow(() -> new RuntimeException("Anomaly not found"));

        a.setActive(false);
        a.setEndTime(req != null && req.endTime != null ? req.endTime : Instant.now());

        if (req != null && req.details != null && !req.details.isBlank()) {
            a.setDetails(req.details);
        }

        return toDto(a);
    }

    private AnomalyDto toDto(Anomaly a) {
        AnomalyDto dto = new AnomalyDto();
        dto.id = a.getId();
        dto.binId = a.getBin() != null ? a.getBin().getId() : null;
        dto.anomalyType = a.getAnomalyType();
        dto.score = a.getScore();
        dto.details = a.getDetails();
        dto.startTime = a.getStartTime();
        dto.endTime = a.getEndTime();
        dto.detectedAt = a.getDetectedAt();
        dto.modelName = a.getModelName();
        dto.active = a.isActive();
        return dto;
    }
}