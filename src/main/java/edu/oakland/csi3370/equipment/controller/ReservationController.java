package edu.oakland.csi3370.equipment.controller;

import edu.oakland.csi3370.equipment.dto.ReservationRequest;
import edu.oakland.csi3370.equipment.dto.ReservationResponse;
import edu.oakland.csi3370.equipment.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /** FR-8: POST /api/reservations  body: {"userId": 10, "equipmentId": 101} */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse createReservation(@Valid @RequestBody ReservationRequest request) {
        return ReservationResponse.from(
                reservationService.createReservation(request.userId(), request.equipmentId()));
    }
}
