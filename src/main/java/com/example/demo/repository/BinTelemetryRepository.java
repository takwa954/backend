package com.example.demo.repository;

import com.example.demo.entity.BinTelemetry;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BinTelemetryRepository extends JpaRepository<BinTelemetry, Long> {

    List<BinTelemetry> findByBinIdOrderByTimestampDesc(Long binId, Pageable pageable);

    @Query(value = """
        SELECT DISTINCT ON (bt.bin_id) bt.*
        FROM bin_telemetry bt
        ORDER BY bt.bin_id, bt.timestamp DESC
    """, nativeQuery = true)
    List<BinTelemetry> findLatestForAllBins();
}