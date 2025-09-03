package com.voyagesaffaires.forumservice.web;

import com.voyagesaffaires.forumservice.forum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/forum")
public class ForumController {
    private final ForumPostRepository postRepo;
    private final ForumReactionRepository reactRepo;
    public ForumController(ForumPostRepository p, ForumReactionRepository r) { this.postRepo = p; this.reactRepo = r; }

    private static class AuthCtx { final Long uid; final Long cid; AuthCtx(Long u, Long c){uid=u;cid=c;} }
    private AuthCtx ctx(Map<String,String> headers) {
        Long uid = headers.get("x-auth-uid") != null ? Long.valueOf(headers.get("x-auth-uid")) : null;
        Long cid = headers.get("x-auth-companyid") != null ? Long.valueOf(headers.get("x-auth-companyid")) : null;
        if (uid == null || cid == null) throw new SecurityException("Missing auth headers");
        return new AuthCtx(uid, cid);
    }

    public static class PostBody { @NotBlank public String title; @NotBlank public String content; }

    @PostMapping("/posts")
    public ResponseEntity<Map<String,Object>> create(@RequestHeader Map<String,String> headers, @Valid @RequestBody PostBody body) {
        var c = ctx(headers); var p = new ForumPost(); p.setCompanyId(c.cid); p.setUserId(c.uid); p.setTitle(body.title); p.setContent(body.content); postRepo.save(p);
        return ResponseEntity.ok(Map.of("id", p.getId())); }

    @GetMapping("/posts")
    public ResponseEntity<List<Map<String,Object>>> list(@RequestHeader Map<String,String> headers) {
        var c = ctx(headers);
        List<Map<String,Object>> list = postRepo.findByCompanyIdOrderByCreatedAtDesc(c.cid).stream().map(p ->
                Map.<String,Object>of(
                        "id", p.getId(),
                        "title", p.getTitle(),
                        "content", p.getContent(),
                        "userId", p.getUserId()
                )
        ).toList();
        return ResponseEntity.ok(list);
    }

    public static class ReactionBody { @NotBlank public String type; }

    @PostMapping("/{postId}/react")
    public ResponseEntity<Map<String,Object>> react(@RequestHeader Map<String,String> headers, @PathVariable Long postId, @Valid @RequestBody ReactionBody body) {
        var c = ctx(headers);
        var existing = reactRepo.findByPostIdAndUserId(postId, c.uid);
        if (existing.isPresent()) {
            var r = existing.get();
            if (r.getType().equalsIgnoreCase(body.type)) { reactRepo.delete(r); return ResponseEntity.ok(Map.of("status","removed")); }
            r.setType(body.type.toUpperCase()); reactRepo.save(r); return ResponseEntity.ok(Map.of("status","updated"));
        } else {
            var r = new ForumReaction(); r.setPostId(postId); r.setUserId(c.uid); r.setType(body.type.toUpperCase()); reactRepo.save(r); return ResponseEntity.ok(Map.of("status","added"));
        }
    }
}
