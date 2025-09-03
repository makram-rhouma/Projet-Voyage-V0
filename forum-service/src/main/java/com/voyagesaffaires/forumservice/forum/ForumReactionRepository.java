package com.voyagesaffaires.forumservice.forum;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ForumReactionRepository extends JpaRepository<ForumReaction, Long> {
    Optional<ForumReaction> findByPostIdAndUserId(Long postId, Long userId);
}
