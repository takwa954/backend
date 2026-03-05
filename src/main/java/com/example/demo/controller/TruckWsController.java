package com.example.demo.controller;

import com.example.demo.dto.TruckLocationRequest;
import com.example.demo.dto.TruckLocationResponse;
import com.example.demo.service.TruckLocationService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class TruckWsController {

    private final TruckLocationService truckLocationService;
    private final SimpMessagingTemplate messagingTemplate;

    public TruckWsController(
            TruckLocationService truckLocationService,
            SimpMessagingTemplate messagingTemplate) {
        this.truckLocationService = truckLocationService;
        this.messagingTemplate = messagingTemplate;
    }

    // client sends to: /app/trucks/location
    @MessageMapping("/trucks/location")
    public void receiveLocation(TruckLocationRequest in) {

        TruckLocationResponse saved = truckLocationService.save(in);

        // broadcast to all subscribers
        messagingTemplate.convertAndSend("/topic/trucks", saved);
    }
}