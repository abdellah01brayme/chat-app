package com.awal.demo.userPart.auth.controller;

import org.springframework.web.bind.annotation.RestController;

import com.awal.demo.userPart.auth.dto.request.RegisterRequestDTO;
import com.awal.demo.userPart.auth.dto.request.RequestRefreshTokenDTO;
import com.awal.demo.userPart.auth.dto.response.ResponseRefreshTokenDTO;
import com.awal.demo.userPart.auth.service.LoginService;
import com.awal.demo.userPart.auth.service.RefreshTokenService;
import com.awal.demo.userPart.auth.dto.request.AuthRequestDTO;
import com.awal.demo.userPart.auth.dto.response.AuthResponseDTO;
import com.awal.demo.userPart.users.dto.response.UserResponseDTO;
import com.awal.demo.userPart.users.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Validated
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    final private UserService useservice;
    final private LoginService loginService;
    final private RefreshTokenService refreshTokenService;

    public AuthController(UserService useservice, LoginService loginService, RefreshTokenService refreshTokenService) {
        this.useservice = useservice;
        this.loginService = loginService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody RegisterRequestDTO userDto) {
        UserResponseDTO createdUser = useservice.createUser(userDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> loginController(@Valid @RequestBody AuthRequestDTO userDto) {
        return ResponseEntity.ok(loginService.login(userDto));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ResponseRefreshTokenDTO> refreshToken(@Valid @RequestBody RequestRefreshTokenDTO reftoken) {
        return ResponseEntity.ok(refreshTokenService.refreshToken(reftoken));
    }

}
