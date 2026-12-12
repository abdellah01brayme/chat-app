package com.awal.demo.userPart.auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.awal.demo.userPart.auth.dto.request.AuthRequestDTO;
import com.awal.demo.userPart.auth.dto.response.AuthResponseDTO;
import com.awal.demo.userPart.users.model.User;

@Service
public class LoginService {

    final private AuthenticationManager authenticationManager;
    final private JwtService jwtService;
    final private RefreshTokenService refreshTokenService;

    public LoginService(AuthenticationManager authenticationManager, JwtService jwtService,
            RefreshTokenService refreshTokenService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public AuthResponseDTO login(AuthRequestDTO auth) {
        Authentication authentication = new UsernamePasswordAuthenticationToken(auth.email(), auth.password());
        Authentication result = authenticationManager.authenticate(authentication);

        User user = (User) result.getPrincipal();// because it return an Obejct type
        String accessToken = jwtService.generateToken(user.getId().toString(), user.getRole().toString());
        String refreshToken = refreshTokenService.createRefreshToken(user).getRefreshToken();

        return new AuthResponseDTO(accessToken, refreshToken);
    }
}
