package com.voyagesaffaires.authservice.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class RegisterCompanyRequest {
    @NotBlank public String companyName;
    public String domainActivity;
    public String country;
    @NotBlank public String username;
    @Email @NotBlank public String email;
    @NotBlank public String password;
}
