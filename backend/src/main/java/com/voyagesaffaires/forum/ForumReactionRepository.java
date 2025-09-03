package com.voyagesaffaires.forum;

import com.voyagesaffaires.users.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ForumReactionRepository extends JpaRepository<ForumReaction, Long> {
    Optional<ForumReaction> findByPostIdAndUser(Long postId, User user);
}
