package com.voyagesaffaires.authservice.web.dto;

import jakarta.validation.constraints.NotBlank;

public class AcceptInviteRequest {
    @NotBlank public String token;
    @NotBlank public String username;
    @NotBlank public String password;
}
