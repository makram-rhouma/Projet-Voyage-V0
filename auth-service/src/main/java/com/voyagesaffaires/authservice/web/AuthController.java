package com.voyagesaffaires.authservice.web;

import com.voyagesaffaires.authservice.common.InvitationStatus;
import com.voyagesaffaires.authservice.common.Role;
import com.voyagesaffaires.authservice.invitations.Invitation;
import com.voyagesaffaires.authservice.invitations.InvitationRepository;
import com.voyagesaffaires.authservice.security.JwtService;
import com.voyagesaffaires.authservice.users.Company;
import com.voyagesaffaires.authservice.users.CompanyRepository;
import com.voyagesaffaires.authservice.users.User;
import com.voyagesaffaires.authservice.users.UserRepository;
import com.voyagesaffaires.authservice.web.dto.AcceptInviteRequest;
import com.voyagesaffaires.authservice.web.dto.LoginRequest;
import com.voyagesaffaires.authservice.web.dto.RegisterCompanyRequest;
import com.voyagesaffaires.authservice.web.dto.TokenResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final InvitationRepository invitationRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService, UserRepository userRepository, CompanyRepository companyRepository, InvitationRepository invitationRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.invitationRepository = invitationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.identifier, req.password));
        UserDetails principal = (UserDetails) auth.getPrincipal();
        User user = userRepository.findByUsernameIgnoreCase(principal.getUsername()).orElseThrow();
        String access = jwtService.generateToken(user.getUsername(), Map.of(
                "role", user.getRole().name(),
                "uid", user.getId(),
                "companyId", user.getCompany() != null ? user.getCompany().getId() : null
        ), 900);
        String refresh = jwtService.generateToken(user.getUsername(), Map.of("type","refresh","uid", user.getId()), 604800);
        return ResponseEntity.ok(new TokenResponse(access, refresh));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody Map<String,String> body) {
        var jws = jwtService.parse(body.get("refreshToken"));
        if (!"refresh".equals(jws.getBody().get("type"))) return ResponseEntity.badRequest().build();
        String subject = jws.getBody().getSubject();
        Long uid = ((Number) jws.getBody().get("uid")).longValue();
        User user = userRepository.findByUsernameIgnoreCase(subject).orElseThrow();
        String access = jwtService.generateToken(user.getUsername(), Map.of(
                "role", user.getRole().name(),
                "uid", uid,
                "companyId", user.getCompany() != null ? user.getCompany().getId() : null
        ), 900);
        return ResponseEntity.ok(new TokenResponse(access, body.get("refreshToken")));
    }

    @PostMapping("/register-company")
    public ResponseEntity<Map<String,Object>> registerCompany(@Valid @RequestBody RegisterCompanyRequest req) {
        if (userRepository.existsByRole(Role.ADMIN)) return ResponseEntity.status(400).body(Map.of("error","ADMIN already exists"));
        Company c = new Company(); c.setName(req.companyName); c.setDomainActivity(req.domainActivity); c.setCountry(req.country); companyRepository.save(c);
        User u = new User(); u.setUsername(req.username); u.setEmail(req.email); u.setPasswordHash(passwordEncoder.encode(req.password)); u.setRole(Role.ADMIN); u.setCompany(c); userRepository.save(u);
        return ResponseEntity.ok(Map.of("userId", u.getId(), "companyId", c.getId()));
    }

    @PostMapping("/bootstrap")
    public ResponseEntity<Map<String,Object>> bootstrap(@Valid @RequestBody RegisterCompanyRequest req) { return registerCompany(req); }

    @PostMapping("/accept-invite")
    public ResponseEntity<Map<String,Object>> acceptInvite(@Valid @RequestBody AcceptInviteRequest req) {
        Invitation inv = invitationRepository.findByToken(req.token).orElseThrow(() -> new IllegalArgumentException("Invalid token"));
        if (inv.getStatus() != InvitationStatus.PENDING || inv.getExpiresAt().isBefore(Instant.now())) return ResponseEntity.status(400).body(Map.of("error","Invitation invalid or expired"));
        User u = new User(); u.setUsername(req.username); u.setEmail(inv.getEmail()); u.setPasswordHash(passwordEncoder.encode(req.password)); u.setRole(Role.EMPLOYE); u.setCompany(inv.getCompany()); userRepository.save(u);
        inv.setStatus(InvitationStatus.ACCEPTED); invitationRepository.save(inv);
        return ResponseEntity.ok(Map.of("userId", u.getId(), "companyId", u.getCompany().getId()));
    }

    public static class InviteBody { public String email; }

    @PostMapping("/companies/{id}/invite")
    public ResponseEntity<Map<String,Object>> invite(@PathVariable Long id, @RequestBody InviteBody body) {
        Company c = companyRepository.findById(id).orElseThrow();
        Invitation inv = new Invitation();
        inv.setCompany(c); inv.setEmail(body.email); inv.setToken(UUID.randomUUID().toString()); inv.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        invitationRepository.save(inv);
        return ResponseEntity.ok(Map.of("invitationId", inv.getId(), "token", inv.getToken()));
    }
}
