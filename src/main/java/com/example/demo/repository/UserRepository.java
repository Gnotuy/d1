package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // 无需写任何方法，JpaRepository 已提供 CRUD 等基础操作
    Optional<User> findByUsername(String username);
}