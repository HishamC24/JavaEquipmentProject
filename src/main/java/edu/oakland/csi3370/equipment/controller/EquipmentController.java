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

import edu.oakland.csi3370.equipment.dto.CreateEquipmentRequest;
import edu.oakland.csi3370.equipment.dto.EquipmentAvailability;
import edu.oakland.csi3370.equipment.dto.EquipmentResponse;
import edu.oakland.csi3370.equipment.dto.UpdateEquipmentRequest;
import edu.oakland.csi3370.equipment.service.EquipmentService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    /**
     * FR-6: GET /api/equipment?type=Laptop&availableOnly=true (both optional)
     */
    @GetMapping
    public List<EquipmentResponse> searchEquipment(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "false") boolean availableOnly) {
        return equipmentService.searchEquipment(type, availableOnly).stream()
                .map(EquipmentResponse::from)
                .toList();
    }

    /**
     * GET /api/equipment/{id}
     */
    @GetMapping("/{id}")
    public EquipmentResponse getEquipment(@PathVariable Long id) {
        return EquipmentResponse.from(equipmentService.getEquipment(id));
    }

    /**
     * FR-7: GET /api/equipment/{id}/availability
     */
    @GetMapping("/{id}/availability")
    public EquipmentAvailability getAvailability(@PathVariable Long id) {
        return equipmentService.getAvailability(id);
    }

    /**
     * FR-5: POST /api/equipment (staff only)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipmentResponse addEquipment(
            @RequestHeader("X-Staff-Id") Long staffId,
            @Valid @RequestBody CreateEquipmentRequest request) {
        return EquipmentResponse.from(equipmentService.addEquipment(
                staffId, request.equipmentId(), request.name(), request.type(), request.status()));
    }

    /**
     * FR-5: PUT /api/equipment/{id} (staff only)
     */
    @PutMapping("/{id}")
    public EquipmentResponse updateEquipment(
            @RequestHeader("X-Staff-Id") Long staffId,
            @PathVariable Long id,
            @RequestBody UpdateEquipmentRequest request) {
        return EquipmentResponse.from(equipmentService.updateEquipment(
                staffId, id, request.name(), request.type(), request.status()));
    }
}
