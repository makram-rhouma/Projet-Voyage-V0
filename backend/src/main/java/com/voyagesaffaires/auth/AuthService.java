package com.voyagesaffaires.auth;

import com.voyagesaffaires.auth.dto.AcceptInviteRequest;
import com.voyagesaffaires.auth.dto.RegisterCompanyRequest;
import com.voyagesaffaires.common.InvitationStatus;
import com.voyagesaffaires.common.Role;
import com.voyagesaffaires.invitations.Invitation;
import com.voyagesaffaires.invitations.InvitationRepository;
import com.voyagesaffaires.users.Company;
import com.voyagesaffaires.users.CompanyRepository;
import com.voyagesaffaires.users.User;
import com.voyagesaffaires.users.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final InvitationRepository invitationRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(CompanyRepository companyRepository, UserRepository userRepository, InvitationRepository invitationRepository, PasswordEncoder passwordEncoder) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.invitationRepository = invitationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerCompanyAndAdmin(RegisterCompanyRequest req) {
        // Only allowed if no ADMIN exists yet
        if (userRepository.existsByRole(Role.ADMIN)) {
            throw new IllegalStateException("An ADMIN already exists");
        }
        Company c = new Company();
        c.setName(req.getCompanyName());
        c.setCountry(req.getCountry());
        c.setDomainActivity(req.getDomainActivity());
        companyRepository.save(c);

        User u = new User();
        u.setUsername(req.getUsername());
        u.setEmail(req.getEmail());
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        u.setRole(Role.ADMIN);
        u.setCompany(c);
        userRepository.save(u);
        return u;
    }

    @Transactional
    public Invitation createInvitation(Long companyId, String email) {
        Company company = companyRepository.findById(companyId).orElseThrow();
        Invitation inv = new Invitation();
        inv.setCompany(company);
        inv.setEmail(email);
        inv.setToken(UUID.randomUUID().toString());
        inv.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        return invitationRepository.save(inv);
    }

    @Transactional
    public User acceptInvite(AcceptInviteRequest req) {
        Invitation inv = invitationRepository.findByToken(req.getToken())
                .orElseThrow(() -> new IllegalArgumentException("Invalid token"));
        if (inv.getStatus() != InvitationStatus.PENDING || inv.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalStateException("Invitation invalid or expired");
        }
        User u = new User();
        u.setUsername(req.getUsername());
        u.setEmail(inv.getEmail());
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        u.setRole(Role.EMPLOYE);
        u.setCompany(inv.getCompany());
        userRepository.save(u);
        inv.setStatus(InvitationStatus.ACCEPTED);
        invitationRepository.save(inv);
        return u;
    }
}
