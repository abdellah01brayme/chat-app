package com.awal.demo.userPart.auth.service;

import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.awal.demo.userPart.auth.dto.request.RequestRefreshTokenDTO;
import com.awal.demo.userPart.auth.dto.response.ResponseRefreshTokenDTO;
import com.awal.demo.userPart.auth.model.RefreshTokens;
import com.awal.demo.userPart.auth.repository.RefreshTokenRepository;
import com.awal.demo.userPart.exeptions.InvalidToken;
import com.awal.demo.userPart.users.model.User;

@Service 
public class RefreshTokenService {

    final private RefreshTokenRepository refreshTokenRepository;
    final private JwtService jwtService;
    final private long expirationTime;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, JwtService jwtService, @Value("${jwt.expirationreftoken}")long expirationTime)
    {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.expirationTime = expirationTime;
    }

    @Transactional 
    public RefreshTokens createRefreshToken(User user)
    {
        RefreshTokens reftoken = refreshTokenRepository.findByUser(user).orElse(new RefreshTokens());

        reftoken.setUser(user);
        reftoken.setRefreshToken(jwtService.generateRefreshToken());
        reftoken.setExpiryDate(new Date(System.currentTimeMillis() + expirationTime));

        return refreshTokenRepository.save(reftoken);
    }

    @Transactional(noRollbackFor = InvalidToken.class)
    public RefreshTokens VarifyRefreshToken(String reftoken)
    {
        RefreshTokens refreshToken = refreshTokenRepository.findByRefreshToken(reftoken)
            .orElseThrow(() -> new InvalidToken("Refresh token not found"));
        
        if (refreshToken.getExpiryDate().before(new Date()))
        {
            refreshTokenRepository.delete(refreshToken);
            throw new InvalidToken("Refresh token expired, please login again");
        }
        
        return refreshToken;
    }

    public ResponseRefreshTokenDTO refreshToken(RequestRefreshTokenDTO reftoken)
    {
        RefreshTokens refreshToken = VarifyRefreshToken(reftoken.refreshToken());
        User user = refreshToken.getUser();
        String newAccessToken = jwtService.generateToken(user.getId().toString(), user.getRole().toString());

        return  new ResponseRefreshTokenDTO(newAccessToken);
    }
}
