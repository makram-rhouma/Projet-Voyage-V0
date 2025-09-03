package com.voyagesaffaires.forum;

import com.voyagesaffaires.users.User;
import com.voyagesaffaires.users.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/forum")
public class ForumController {

    private final ForumPostRepository postRepository;
    private final ForumReactionRepository reactionRepository;
    private final UserRepository userRepository;

    public ForumController(ForumPostRepository postRepository, ForumReactionRepository reactionRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.reactionRepository = reactionRepository;
        this.userRepository = userRepository;
    }

    public static class PostBody { @NotBlank public String title; @NotBlank public String content; }

    @PostMapping("/posts")
    @Operation(summary = "Create forum post in my company")
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody PostBody body) {
        User u = currentUser();
        ForumPost p = new ForumPost();
        p.setUser(u);
        p.setCompany(u.getCompany());
        p.setTitle(body.title);
        p.setContent(body.content);
        postRepository.save(p);
        return ResponseEntity.ok(Map.of("id", p.getId()));
    }

    @GetMapping("/posts")
    public ResponseEntity<List<Map<String, Object>>> list() {
        User u = currentUser();
        var posts = postRepository.findByCompanyOrderByCreatedAtDesc(u.getCompany()).stream().map(p -> Map.of(
                "id", p.getId(), "title", p.getTitle(), "content", p.getContent(), "userId", p.getUser().getId()
        )).toList();
        return ResponseEntity.ok(posts);
    }

    public static class ReactionBody { @NotBlank public String type; }

    @PostMapping("/{postId}/react")
    @Operation(summary = "Like/Dislike idempotent toggle per user")
    public ResponseEntity<Map<String, Object>> react(@PathVariable Long postId, @Valid @RequestBody ReactionBody body) {
        User u = currentUser();
        var post = postRepository.findById(postId).orElseThrow();
        if (!post.getCompany().getId().equals(u.getCompany().getId())) return ResponseEntity.status(403).build();
        var existing = reactionRepository.findByPostIdAndUser(postId, u);
        if (existing.isPresent()) {
            var r = existing.get();
            if (r.getType().equalsIgnoreCase(body.type)) {
                reactionRepository.delete(r); // toggle off
                return ResponseEntity.ok(Map.of("status", "removed"));
            } else {
                r.setType(body.type.toUpperCase());
                reactionRepository.save(r);
                return ResponseEntity.ok(Map.of("status", "updated"));
            }
        } else {
            var r = new ForumReaction();
            r.setPost(post);
            r.setUser(u);
            r.setType(body.type.toUpperCase());
            reactionRepository.save(r);
            return ResponseEntity.ok(Map.of("status", "added"));
        }
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByUsernameIgnoreCase(auth.getName()).orElseThrow();
    }
}
