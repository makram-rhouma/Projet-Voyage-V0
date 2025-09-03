package com.voyagesaffaires.invitations;

import com.voyagesaffaires.common.Role;
import com.voyagesaffaires.users.User;
import com.voyagesaffaires.users.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/companies")
public class InvitationController {

    private final InvitationRepository invitationRepository;
    private final com.voyagesaffaires.auth.AuthService authService;
    private final UserRepository userRepository;

    public InvitationController(InvitationRepository invitationRepository, com.voyagesaffaires.auth.AuthService authService, UserRepository userRepository) {
        this.invitationRepository = invitationRepository;
        this.authService = authService;
        this.userRepository = userRepository;
    }

    public static class InviteRequest {
        @Email @NotBlank
        public String email;
    }

    @PostMapping("/{companyId}/invite")
    @PreAuthorize("hasAnyRole('ADMIN','ENTREPRISE')")
    @Operation(summary = "Invite an employee by email")
    public ResponseEntity<Map<String, Object>> invite(@PathVariable Long companyId, @RequestBody InviteRequest req) {
        // Ensure current user is ENTREPRISE and belongs to the company
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User u = userRepository.findByUsernameIgnoreCase(auth.getName()).orElseThrow();
        if (u.getRole() != Role.ENTREPRISE && u.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403).build();
        }
        if (u.getRole() != Role.ADMIN && (u.getCompany() == null || !u.getCompany().getId().equals(companyId))) {
            return ResponseEntity.status(403).build();
        }
        Invitation inv = authService.createInvitation(companyId, req.email);
        // Mock email send: return token in response
        return ResponseEntity.ok(Map.of("invitationId", inv.getId(), "token", inv.getToken(), "expiresAt", inv.getExpiresAt()));
    }
}
