package com.voyagesaffaires.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class RegisterCompanyRequest {
    @NotBlank
    private String companyName;
    private String domainActivity;
    private String country;

    @NotBlank
    private String username;
    @Email @NotBlank
    private String email;
    @NotBlank
    private String password;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getDomainActivity() { return domainActivity; }
    public void setDomainActivity(String domainActivity) { this.domainActivity = domainActivity; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
