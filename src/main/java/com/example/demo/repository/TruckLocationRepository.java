package com.example.demo.repository;

import com.example.demo.entity.TruckLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface TruckLocationRepository extends JpaRepository<TruckLocation, Long> {

  @Query("select tl from TruckLocation tl where tl.driver.id = :driverId order by tl.timestamp desc")
  Optional<TruckLocation> findLatestByDriverId(Long driverId);
}