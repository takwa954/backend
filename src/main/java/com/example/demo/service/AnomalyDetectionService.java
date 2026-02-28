package com.example.demo.service;

import com.example.demo.entity.Anomaly;
import com.example.demo.entity.Bin;
import com.example.demo.entity.BinTelemetry;
import com.example.demo.repository.AnomalyRepository;
import com.example.demo.repository.BinTelemetryRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class AnomalyDetectionService {

    private final BinTelemetryRepository telemetryRepository;
    private final AnomalyRepository anomalyRepository;

    public AnomalyDetectionService(BinTelemetryRepository telemetryRepository,
                                   AnomalyRepository anomalyRepository) {
        this.telemetryRepository = telemetryRepository;
        this.anomalyRepository = anomalyRepository;
    }

    @Transactional
    public void evaluateAndPersist(Bin bin, BinTelemetry current) {

        Long binId = bin.getId();

        // نجيب آخر 6 readings (newest -> oldest)
        List<BinTelemetry> last = telemetryRepository.findByBinIdOrderByTimestampDesc(
                binId, PageRequest.of(0, 6)
        );

        // 1) OUTLIER
        if (isOutlier(current)) {
            upsertActive(bin, "OUTLIER",
                    BigDecimal.valueOf(0.90),
                    "{\"reason\":\"value out of expected range\"}",
                    current.getTimestamp(),
                    "rules_v1");
        } else {
            closeIfActive(binId, "OUTLIER", current.getTimestamp());
        }

        // 2) PACKET_LOSS (gap كبير بين readings)
        if (last.size() >= 2) {
            BinTelemetry prev = last.get(1);

            Instant prevTs = prev.getTimestamp();
            Instant currTs = current.getTimestamp();

            if (prevTs != null && currTs != null) {
                Duration gap = Duration.between(prevTs, currTs);

                // expected reading frequency (بدّلها حسب سيستامك)
                Duration threshold = Duration.ofMinutes(5);

                if (!gap.isNegative() && gap.compareTo(threshold) > 0) {
                    upsertActive(bin, "PACKET_LOSS",
                            BigDecimal.valueOf(0.75),
                            "{\"gapSeconds\":" + gap.toSeconds() + "}",
                            prevTs, // start time من آخر نقطة صحيحة
                            "rules_v1");
                } else {
                    closeIfActive(binId, "PACKET_LOSS", currTs);
                }
            }
        }

        // 3) STUCK (fill ثابت)
        if (last.size() >= 5 && isStuck(last)) {
            // oldest داخل last (خاطر last: newest -> oldest)
            Instant oldestTs = last.get(last.size() - 1).getTimestamp();

            upsertActive(bin, "STUCK",
                    BigDecimal.valueOf(0.80),
                    "{\"reason\":\"fill level not changing in last readings\"}",
                    oldestTs,
                    "rules_v1");
        } else {
            closeIfActive(binId, "STUCK", current.getTimestamp());
        }

        // 4) DRIFT (قفزة كبيرة بسرعة)
        if (last.size() >= 2 && isDrift(last.get(1), current)) {
            upsertActive(bin, "DRIFT",
                    BigDecimal.valueOf(0.70),
                    "{\"reason\":\"rapid fill change\"}",
                    last.get(1).getTimestamp(),
                    "rules_v1");
        } else {
            closeIfActive(binId, "DRIFT", current.getTimestamp());
        }
    }

    private boolean isOutlier(BinTelemetry t) {
        // fillLevel: short, batteryLevel: short, weightKg: BigDecimal
        short fill = t.getFillLevel();
        short battery = t.getBatteryLevel();
        BigDecimal weight = t.getWeightKg();

        if (fill < 0 || fill > 100) return true;
        if (battery < 0 || battery > 100) return true;
        if (weight != null && weight.compareTo(BigDecimal.ZERO) < 0) return true;

        return false;
    }

    private boolean isStuck(List<BinTelemetry> lastDesc) {
        // lastDesc: newest -> oldest
        // ناخذ أول 5 (newest 5)
        List<BinTelemetry> five = lastDesc.subList(0, 5);

        short first = five.get(0).getFillLevel();
        int tolerance = 1; // +/- 1%

        for (BinTelemetry t : five) {
            short f = t.getFillLevel();
            if (Math.abs((int) f - (int) first) > tolerance) return false;
        }
        return true;
    }

    private boolean isDrift(BinTelemetry prev, BinTelemetry curr) {
        Instant aTs = prev.getTimestamp();
        Instant bTs = curr.getTimestamp();
        if (aTs == null || bTs == null) return false;

        Duration dt = Duration.between(aTs, bTs);
        if (dt.isNegative() || dt.isZero()) return false;

        int a = prev.getFillLevel();
        int b = curr.getFillLevel();
        int delta = Math.abs(b - a);

        // مثال: أكثر من 40% تغيير في أقل من 5 دقايق = drift
        return delta >= 40 && dt.compareTo(Duration.ofMinutes(5)) <= 0;
    }

    private void upsertActive(Bin bin,
                              String type,
                              BigDecimal score,
                              String detailsJson,
                              Instant startTime,
                              String modelName) {

        Long binId = bin.getId();

        Anomaly a = anomalyRepository
                .findFirstByBinIdAndAnomalyTypeAndActiveTrue(binId, type)
                .orElseGet(() -> {
                    Anomaly n = new Anomaly();
                    n.setBin(bin);
                    n.setAnomalyType(type);
                    n.setStartTime(startTime != null ? startTime : Instant.now());
                    n.setActive(true);
                    return n;
                });

        a.setScore(score);
        a.setDetails(detailsJson);
        a.setModelName(modelName);
        a.setDetectedAt(Instant.now());
        a.setActive(true);

        anomalyRepository.save(a);
    }

    private void closeIfActive(Long binId, String type, Instant endTime) {
        anomalyRepository.findFirstByBinIdAndAnomalyTypeAndActiveTrue(binId, type)
                .ifPresent(a -> {
                    a.setActive(false);
                    a.setEndTime(endTime != null ? endTime : Instant.now());
                    anomalyRepository.save(a);
                });
    }
}