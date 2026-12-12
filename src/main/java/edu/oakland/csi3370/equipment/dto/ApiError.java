package edu.oakland.csi3370.equipment.dto;

public record ApiError(int status, String error, String message) {

}
