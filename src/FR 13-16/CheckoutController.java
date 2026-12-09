package com.csi3370.equipment.controller;

import com.csi3370.equipment.dto.CheckoutRequest;
import com.csi3370.equipment.dto.CheckoutResponse;
import com.csi3370.equipment.service.CheckoutService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/* The acting staff member is identified by the X-Staff-Id header. This stands in for real authentication
 */
@RestController
@RequestMapping("/api/checkouts")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CheckoutResponse checkoutEquipment(@RequestHeader("X-Staff-Id") Long staffId, @Valid @RequestBody CheckoutRequest request) {
        return CheckoutResponse.from(
                checkoutService.checkoutEquipment(staffId, request.userId(), request.equipmentId()));
    }

    @PutMapping("/{id}/return")
    public CheckoutResponse returnEquipment(@RequestHeader("X-Staff-Id") Long staffId,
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
