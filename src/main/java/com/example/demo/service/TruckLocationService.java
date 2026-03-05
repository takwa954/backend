package com.example.demo.service;

import com.example.demo.dto.TruckLocationRequest;
import com.example.demo.dto.TruckLocationResponse;
import com.example.demo.entity.Driver;
import com.example.demo.entity.TruckLocation;
import com.example.demo.repository.DriverRepository;
import com.example.demo.repository.TruckLocationRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class TruckLocationService {

    private final TruckLocationRepository truckLocationRepository;
    private final DriverRepository driverRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public TruckLocationService(
            TruckLocationRepository truckLocationRepository,
            DriverRepository driverRepository,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.truckLocationRepository = truckLocationRepository;
        this.driverRepository = driverRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public TruckLocationResponse save(TruckLocationRequest in) {

        Driver driver = driverRepository.findById(in.driverId)
                .orElseThrow(() ->
                        new RuntimeException("Driver not found: " + in.driverId));

        TruckLocation location = new TruckLocation();
        location.setDriver(driver);
        location.setLat(in.lat);
        location.setLng(in.lng);

        location.setSpeedKmh(in.speedKmh == null ? null : BigDecimal.valueOf(in.speedKmh));
        location.setHeadingDeg(in.headingDeg == null ? null : BigDecimal.valueOf(in.headingDeg));

        location.setTimestamp(Instant.now());

        TruckLocation saved = truckLocationRepository.save(location);

        TruckLocationResponse resp = TruckLocationResponse.of(
                driver.getId(),
                saved.getLat(),
                saved.getLng(),
                saved.getSpeedKmh() == null ? null : saved.getSpeedKmh().doubleValue(),
                saved.getHeadingDeg() == null ? null : saved.getHeadingDeg().doubleValue(),
                saved.getTimestamp()
        );

        // ✅ ابعث message للـ WebSocket subscribers
        messagingTemplate.convertAndSend("/topic/truck-locations", resp);

        return resp;
    }
}