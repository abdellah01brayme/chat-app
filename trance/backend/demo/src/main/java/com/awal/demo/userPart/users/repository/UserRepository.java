package com.awal.demo.userPart.users.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.awal.demo.userPart.users.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findUserById(Long id);
    List<User> findByUsernameContainingIgnoreCase(String username);
    Optional<User> findUserByEmail(String email);
    boolean existsByEmail(String email);
}
