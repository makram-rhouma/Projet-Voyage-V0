package com.voyagesaffaires.authservice.invitations;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import com.voyagesaffaires.authservice.common.InvitationStatus;

public interface InvitationRepository extends JpaRepository<Invitation, Long> {
    Optional<Invitation> findByToken(String token);
    long countByStatus(InvitationStatus status);
}
