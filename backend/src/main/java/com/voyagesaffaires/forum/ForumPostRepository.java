package com.voyagesaffaires.forum;

import com.voyagesaffaires.users.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ForumPostRepository extends JpaRepository<ForumPost, Long> {
    List<ForumPost> findByCompanyOrderByCreatedAtDesc(Company company);
}
