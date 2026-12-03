package com.example.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateRoleRequest {
    @NotBlank(message = "Role is required")
    @Pattern(
            regexp = "CUSTOMER|ADMIN|WAREHOUSE|DELIVERY_AGENT",
            message = "Invalid role"
    )
    private String role;

    public UpdateRoleRequest() {
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

}
