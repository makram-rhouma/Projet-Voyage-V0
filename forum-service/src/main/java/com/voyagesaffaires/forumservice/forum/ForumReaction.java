package com.voyagesaffaires.forumservice.forum;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "forum_reactions", uniqueConstraints = @UniqueConstraint(columnNames = {"post_id","user_id"}))
public class ForumReaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "post_id", nullable = false)
    private Long postId;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(nullable = false)
    private String type; // LIKE | DISLIKE
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    public Long getId() { return id; }
    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
