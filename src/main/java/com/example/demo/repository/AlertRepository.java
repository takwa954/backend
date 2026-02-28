package com.example.demo.repository;

import com.example.demo.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByBinIdOrderByCreatedAtDesc(Long binId);

    List<Alert> findByResolvedFalseOrderByCreatedAtDesc();

    List<Alert> findByBinIdAndResolvedFalseOrderByCreatedAtDesc(Long binId);
}