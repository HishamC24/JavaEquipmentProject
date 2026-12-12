package edu.oakland.csi3370.equipment.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.oakland.csi3370.equipment.domain.UserActivity;
import edu.oakland.csi3370.equipment.dto.UserRoleResponse;
import edu.oakland.csi3370.equipment.service.UserActivityService;
import edu.oakland.csi3370.equipment.service.UserRoleService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRoleService userRoleService;
    private final UserActivityService userActivityService;

    public UserController(UserRoleService userRoleService, UserActivityService userActivityService) {
        this.userRoleService = userRoleService;
        this.userActivityService = userActivityService;
    }

    /**
     * FR-1: GET /api/users/{id}/role
     */
    @GetMapping("/{id}/role")
    public UserRoleResponse getUserRole(@PathVariable Long id) {
        return new UserRoleResponse(id, userRoleService.getUserRole(id));
    }

    /**
     * FR-2: GET /api/users/{id}/activity (active reservation and checkout ids)
     */
    @GetMapping("/{id}/activity")
    public UserActivity getUserActivity(@PathVariable Long id) {
        return userActivityService.getUserActivity(id);
    }
}
