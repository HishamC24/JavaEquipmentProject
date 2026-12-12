package edu.oakland.csi3370.equipment.dto;

import edu.oakland.csi3370.equipment.domain.Role;

public record UserRoleResponse(Long userId, Role role) {

}
