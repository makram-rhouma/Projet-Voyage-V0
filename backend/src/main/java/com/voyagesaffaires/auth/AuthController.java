package com.voyagesaffaires.auth;

import com.voyagesaffaires.auth.dto.AcceptInviteRequest;
import com.voyagesaffaires.auth.dto.LoginRequest;
import com.voyagesaffaires.auth.dto.RegisterCompanyRequest;
import com.voyagesaffaires.auth.dto.TokenResponse;
import com.voyagesaffaires.users.User;
import com.voyagesaffaires.users.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final AuthService authService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService, UserRepository userRepository, AuthService authService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Login with email or username and password")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.getIdentifier(), req.getPassword()));
        UserDetails principal = (UserDetails) auth.getPrincipal();
        User user = userRepository.findByUsernameIgnoreCase(principal.getUsername()).orElseThrow();
        String access = jwtService.generateToken(user.getUsername(), Map.of("role", user.getRole().name(), "uid", user.getId()), 900); // 15m
        String refresh = jwtService.generateToken(user.getUsername(), Map.of("type", "refresh", "uid", user.getId()), 604800); // 7d
        return ResponseEntity.ok(new TokenResponse(access, refresh));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody Map<String, String> body) {
        String refresh = body.get("refreshToken");
        var jws = jwtService.parse(refresh);
        if (!"refresh".equals(jws.getBody().get("type"))) {
            return ResponseEntity.badRequest().build();
        }
        String subject = jws.getBody().getSubject();
        Long uid = ((Number) jws.getBody().get("uid")).longValue();
        User user = userRepository.findByUsernameIgnoreCase(subject).orElseThrow();
        String access = jwtService.generateToken(user.getUsername(), Map.of("role", user.getRole().name(), "uid", uid), 900);
        return ResponseEntity.ok(new TokenResponse(access, refresh));
    }

    @PostMapping("/register-company")
    @Operation(summary = "Create first company and ADMIN when none exists")
    public ResponseEntity<Map<String, Object>> registerCompany(@Valid @RequestBody RegisterCompanyRequest req) {
        User u = authService.registerCompanyAndAdmin(req);
        return ResponseEntity.ok(Map.of("userId", u.getId(), "companyId", u.getCompany().getId()));
    }

    @PostMapping("/accept-invite")
    public ResponseEntity<Map<String, Object>> acceptInvite(@Valid @RequestBody AcceptInviteRequest req) {
        User u = authService.acceptInvite(req);
        return ResponseEntity.ok(Map.of("userId", u.getId(), "companyId", u.getCompany().getId()));
    }

    @PostMapping("/bootstrap")
    @Operation(summary = "Bootstrap ADMIN user if none exists")
    public ResponseEntity<Map<String, Object>> bootstrap(@Valid @RequestBody RegisterCompanyRequest req) {
        User u = authService.registerCompanyAndAdmin(req);
        return ResponseEntity.ok(Map.of("userId", u.getId(), "companyId", u.getCompany().getId()));
    }
}
