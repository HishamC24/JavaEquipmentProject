package edu.oakland.csi3370.equipment.controller;

import edu.oakland.csi3370.equipment.dto.ReservationRequest;
import edu.oakland.csi3370.equipment.dto.ReservationResponse;
import edu.oakland.csi3370.equipment.service.ReservationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // POST /api/reservations  
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse createReservation(@Valid @RequestBody ReservationRequest request) {
        return ReservationResponse.from(
                reservationService.createReservation(request.userId(), request.equipmentId()));
    }

    // GET /api/reservations/{id}
    @GetMapping("/{id}")
    public ReservationResponse getReservation(@PathVariable Long id) {
        return ReservationResponse.from(reservationService.getReservation(id));
    }

    // GET /api/reservations?userId=1 
    @GetMapping
    public List<ReservationResponse> getUserReservations(@RequestParam Long userId) {
        return reservationService.getUserReservations(userId).stream()
                .map(ReservationResponse::from)
                .toList();
    }

    // DELETE /api/reservations/{id}
    @DeleteMapping("/{id}")
    public ReservationResponse cancelReservation(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        return ReservationResponse.from(reservationService.cancelReservation(userId, id));
    }
}
