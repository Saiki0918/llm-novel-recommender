package com.novel.recommendation.repository;

import com.novel.recommendation.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
    User findByEmail(String email);
    User findByWechatId(String wechatId);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}