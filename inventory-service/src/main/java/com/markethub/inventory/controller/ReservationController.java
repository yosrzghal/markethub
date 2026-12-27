package com.markethub.inventory.controller;

import com.markethub.inventory.dto.ReservationResponse;
import com.markethub.inventory.service.ReservationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    /** Résultat de la réservation d'une commande (RESERVED ou REJECTED). */
    @GetMapping("/{orderId}")
    public ReservationResponse get(@PathVariable Long orderId) {
        return service.get(orderId);
    }
}
