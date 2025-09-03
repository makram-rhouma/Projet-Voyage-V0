package com.voyagesaffaires.admin;

import com.voyagesaffaires.common.Role;
import com.voyagesaffaires.users.Company;
import com.voyagesaffaires.users.CompanyRepository;
import com.voyagesaffaires.users.User;
import com.voyagesaffaires.users.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserRepository userRepository, CompanyRepository companyRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public static class CreateUserBody {
        @NotBlank public String username;
        @Email @NotBlank public String email;
        @NotBlank public String password;
        @NotBlank public String role; // ADMIN|ENTREPRISE|EMPLOYE
        public Long companyId;
        public String companyName;
        public String domainActivity;
        public String country;
    }

    @PostMapping("/users")
    @Operation(summary = "ADMIN creates users/companies")
    public Map<String, Object> createUser(@Valid @RequestBody CreateUserBody body) {
        Company company = null;
        if (body.companyId != null) {
            company = companyRepository.findById(body.companyId).orElse(null);
        } else if (body.companyName != null && !body.companyName.isBlank()) {
            Company c = new Company();
            c.setName(body.companyName);
            c.setDomainActivity(body.domainActivity);
            c.setCountry(body.country);
            company = companyRepository.save(c);
        }
        User u = new User();
        u.setUsername(body.username);
        u.setEmail(body.email);
        u.setPasswordHash(passwordEncoder.encode(body.password));
        u.setRole(Role.valueOf(body.role.toUpperCase()));
        u.setCompany(company);
        userRepository.save(u);
        return Map.of("userId", u.getId(), "companyId", company != null ? company.getId() : null);
    }
}
