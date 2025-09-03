package com.voyagesaffaires.authservice.web;

import com.voyagesaffaires.authservice.common.InvitationStatus;
import com.voyagesaffaires.authservice.invitations.InvitationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth/_metrics")
public class MetricsController {
    private final InvitationRepository invitationRepository;
    public MetricsController(InvitationRepository invitationRepository) { this.invitationRepository = invitationRepository; }

    @GetMapping("/invitations")
    public Map<String, Object> invitations() {
        long total = invitationRepository.count();
        long accepted = invitationRepository.countByStatus(InvitationStatus.ACCEPTED);
        return Map.of("invitations", total, "accepted", accepted);
    }
}
