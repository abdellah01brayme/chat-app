package com.awal.demo.userPart.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.awal.demo.userPart.auth.model.RefreshTokens;
import com.awal.demo.userPart.users.model.User;

import java.util.Optional;


public interface RefreshTokenRepository extends JpaRepository<RefreshTokens, Long>
{
    Optional<RefreshTokens> findByUser(User user);
    Optional<RefreshTokens> findByRefreshToken(String token);

}
