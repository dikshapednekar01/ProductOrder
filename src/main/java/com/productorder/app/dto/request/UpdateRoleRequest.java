package com.productorder.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateRoleRequest {

    /**
     * Accepted values: USER, ADMIN, SUPER_ADMIN
     */
    @NotBlank(message = "Role name is required")
    private String roleName;
}
