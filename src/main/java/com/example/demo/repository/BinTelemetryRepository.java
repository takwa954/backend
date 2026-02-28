package com.example.demo.repository;

import com.example.demo.entity.BinTelemetry;
import org.springframework.data.domain.Pageable;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BinTelemetryRepository extends JpaRepository<BinTelemetry, Long> {
	List<BinTelemetry> findByBinIdOrderByTimestampDesc(Long binId, Pageable pageable);
}