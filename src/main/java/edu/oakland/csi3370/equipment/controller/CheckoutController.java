package edu.oakland.csi3370.equipment.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import edu.oakland.csi3370.equipment.dto.CheckoutRequest;
import edu.oakland.csi3370.equipment.dto.CheckoutResponse;
import edu.oakland.csi3370.equipment.service.CheckoutService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/checkouts")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CheckoutResponse checkoutEquipment(
            @RequestHeader("X-Staff-Id") Long staffId,
            @Valid @RequestBody CheckoutRequest request) {
        return CheckoutResponse.from(
                checkoutService.checkoutEquipment(staffId, request.userId(), request.equipmentId()));
    }

    @PutMapping("/{id}/return")
    public CheckoutResponse returnEquipment(
            @RequestHeader("X-Staff-Id") Long staffId,
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean needsMaintenance) {
        return CheckoutResponse.from(checkoutService.returnEquipment(staffId, id, needsMaintenance));
    }

    @GetMapping("/{id}")
    public CheckoutResponse getCheckout(@PathVariable Long id) {
        return CheckoutResponse.from(checkoutService.getCheckout(id));
    }

    @GetMapping
    public List<CheckoutResponse> getUserCheckouts(@RequestParam Long userId) {
        return checkoutService.getUserCheckouts(userId).stream().map(CheckoutResponse::from).toList();
    }
}
