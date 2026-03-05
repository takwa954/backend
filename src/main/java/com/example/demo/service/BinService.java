package com.example.demo.service;

import com.example.demo.dto.BinRequest;
import com.example.demo.dto.BinResponse;
import com.example.demo.entity.Bin;
import com.example.demo.entity.Zone;
import com.example.demo.repository.BinRepository;
import com.example.demo.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.dto.BinTelemetryDTO;
import com.example.demo.entity.BinTelemetry;
import com.example.demo.repository.BinTelemetryRepository;

import java.math.BigDecimal;
import java.time.Instant;

import java.util.List;

@Service
public class BinService {

    private final BinRepository BinRepository ;
    private final ZoneRepository zoneRepo;
    private final BinTelemetryRepository binTelemetryRepository;
    public BinService(BinRepository binRepo, ZoneRepository zoneRepo, BinTelemetryRepository binTelemetryRepository) {
        this.BinRepository = binRepo;
        this.zoneRepo = zoneRepo;
        this.binTelemetryRepository = binTelemetryRepository;
    }

    public List<BinResponse> findAll() {
        return BinRepository.findAll().stream().map(this::toResponse).toList();
    }

    public BinResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public BinResponse create(BinRequest req) {
        if (BinRepository.existsByBinCode(req.binCode)) {
            throw new IllegalArgumentException("bin_code already exists");
        }

        Bin b = new Bin();
        apply(b, req, true);
        return toResponse(BinRepository.save(b));
    }

    @Transactional
    public BinResponse update(Long id, BinRequest req) {
        Bin b = getOrThrow(id);
        apply(b, req, false);
        return toResponse(BinRepository.save(b));
    }

    @Transactional
    public void delete(Long id) {
        if (!BinRepository.existsById(id)) throw new IllegalArgumentException("bin not found");
        BinRepository.deleteById(id);
    }

    private void apply(Bin b, BinRequest req, boolean isCreate) {
        if (isCreate || req.binCode != null) b.setBinCode(req.binCode);
        if (isCreate || req.type != null) b.setType(Bin.BinType.valueOf(req.type));

        if (req.zoneId == null) {
            b.setZone(null);
        } else {
            Zone z = zoneRepo.findById(req.zoneId)
                    .orElseThrow(() -> new IllegalArgumentException("zone not found"));
            b.setZone(z);
        }

        if (isCreate || req.lat != null) b.setLat(req.lat);
        if (isCreate || req.lng != null) b.setLng(req.lng);

        if (isCreate || req.installationDate != null) {
        	   b.setInstallationDate(req.installationDate);
        	}

        if (req.isActive != null) b.setIsActive(req.isActive);
        if (req.notes != null) b.setNotes(req.notes);
    }

    private Bin getOrThrow(Long id) {
        return BinRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("bin not found"));
    }

    private BinResponse toResponse(Bin b) {
        BinResponse r = new BinResponse();
        r.id = b.getId();
        r.binCode = b.getBinCode();
        r.type = b.getType().name();
        r.zoneId = (b.getZone() != null) ? b.getZone().getId() : null;
        r.lat = b.getLat();
        r.lng = b.getLng();
        r.installationDate = b.getInstallationDate();
        r.isActive = b.getIsActive();
        r.notes = b.getNotes();
        r.createdAt = b.getCreatedAt();
        r.updatedAt = b.getUpdatedAt();
        return r;
    }
    @Transactional
public void processTelemetry(BinTelemetryDTO dto) {

    System.out.println("📥 processTelemetry() called for binCode=" + dto.getBinCode());

    Bin bin = BinRepository.findByBinCode(dto.getBinCode())
            .orElseThrow(() -> new RuntimeException("❌ Bin not found: " + dto.getBinCode()));

    System.out.println("✅ Bin found id=" + bin.getId());

    BinTelemetry telemetry = new BinTelemetry();
    telemetry.setBin(bin);
    telemetry.setTimestamp(dto.getTimestamp() != null ? dto.getTimestamp() : Instant.now());
    telemetry.setFillLevel(dto.getFillLevel() != null ? dto.getFillLevel().shortValue() : null);
    telemetry.setWeightKg(dto.getWeightKg() != null ? BigDecimal.valueOf(dto.getWeightKg()) : null);
    telemetry.setBatteryLevel(dto.getBatteryLevel() != null ? dto.getBatteryLevel().shortValue() : null);
    telemetry.setStatus(dto.getStatus() != null ? dto.getStatus() : "OK");
    telemetry.setRssi(dto.getRssi() != null ? dto.getRssi().shortValue() : null);
    telemetry.setSource(dto.getSource() != null ? dto.getSource() : "MQTT_SIM");

    System.out.println("🧾 Telemetry prepared: "
            + "ts=" + telemetry.getTimestamp()
            + ", fill=" + telemetry.getFillLevel()
            + ", weight=" + telemetry.getWeightKg()
            + ", battery=" + telemetry.getBatteryLevel()
            + ", rssi=" + telemetry.getRssi()
            + ", status=" + telemetry.getStatus()
            + ", source=" + telemetry.getSource());

    BinTelemetry saved = binTelemetryRepository.save(telemetry);

    // إذا عندك id في BinTelemetry
    System.out.println("💾 Telemetry saved in DB"
            + (saved.getId() != null ? (" id=" + saved.getId()) : ""));
}

}