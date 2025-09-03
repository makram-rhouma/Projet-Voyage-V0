package com.voyagesaffaires.authservice.web;

import com.voyagesaffaires.authservice.users.User;
import com.voyagesaffaires.authservice.users.UserRepository;
import com.voyagesaffaires.authservice.common.Role;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@Tag(name = "Bootstrap", description = "Initialisation de l'administrateur")
public class AdminBootstrapController {
  private final UserRepository users;
  private final PasswordEncoder encoder;
  public AdminBootstrapController(UserRepository users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }

  @PostMapping("/bootstrap-admin")
  public ResponseEntity<?> bootstrapAdmin(@RequestBody Map<String,String> req) {
    // If an admin exists, reject
    boolean exists = users.findAll().stream().anyMatch(u -> u.getRole() == Role.ADMIN);
    if (exists) return ResponseEntity.badRequest().body(Map.of("error","admin already exists"));
    String email = req.getOrDefault("email", "admin@va.local");
    String password = req.getOrDefault("password", "admin123");
    User u = new User();
    u.setEmail(email);
    u.setUsername(email);
    u.setPasswordHash(encoder.encode(password));
    u.setRole(Role.ADMIN);
    users.save(u);
    return ResponseEntity.ok(Map.of("status","created","email",email));
  }
}
