package com.pras.api.recovery.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResetPasswordRequest {

    @NotBlank(message = "Identifier is required.")
    private String identifier;

    @NotBlank(message = "New password is required.")
    private String newPassword;

}