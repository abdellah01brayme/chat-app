package com.awal.demo.userPart.users.service;


import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.awal.demo.userPart.auth.dto.request.RegisterRequestDTO;
import com.awal.demo.userPart.auth.model.RefreshTokens;
import com.awal.demo.userPart.auth.repository.RefreshTokenRepository;
import com.awal.demo.userPart.enums.UserRole;
import com.awal.demo.userPart.exeptions.EmailAlreadyExistsException;
import com.awal.demo.userPart.exeptions.UserNotFoundException;
import com.awal.demo.userPart.friends.dto.mapper.FriendMapper;
import com.awal.demo.userPart.users.dto.request.UpdateUserRequestDTO;
import com.awal.demo.userPart.users.dto.request.UserSearchRequestDTO;
import com.awal.demo.userPart.users.dto.response.UserResponseDTO;
import com.awal.demo.userPart.users.dto.response.UserSearchResponseDTO;
import com.awal.demo.userPart.users.model.User;
import com.awal.demo.userPart.users.repository.UserRepository;

@Service
public class UserService {

    final private UserRepository userRepository;
    final private PasswordEncoder passwordEncoder;
    final private RefreshTokenRepository refreshTokenRepository;
    final private FriendMapper userMapper;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, FriendMapper userMapper, RefreshTokenRepository refreshTokenRepository)
    {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.refreshTokenRepository = refreshTokenRepository;
    }
    
    public boolean emailExists(String email)
    {
        return userRepository.existsByEmail(email);
    }

    public UserResponseDTO createUser(RegisterRequestDTO userDto)
    { 
        if (emailExists(userDto.email()))
            throw new EmailAlreadyExistsException("Email already exist");
        
        User user = userMapper.toEntity(userDto);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(UserRole.USER);
        return userMapper.entityToDto(userRepository.save(user));
    }

    public UserResponseDTO getProfile(String email)
    {
        return userMapper.entityToDto(userRepository.findUserByEmail(email)
            .orElseThrow(() -> new UserNotFoundException("User Not found")));
    }

    public UserResponseDTO getUserById(Long id)
    {
        return userMapper.entityToDto(userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException("User Not found")));
    }

    @Transactional 
    public UserResponseDTO updateUser(Long id, UpdateUserRequestDTO userDto)
    {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found"));
        user.setName(userDto.name());
        user.setUsername(userDto.username());
        user.setEmail(userDto.email());
        user.setProfilePicture(userDto.profilePicture());

        return userMapper.entityToDto(user);
    }

    @Transactional
    public void deleteUser(Long id)
    {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("No such a user to delete"));
    
        Optional<RefreshTokens> ref = refreshTokenRepository.findByUser(user);
        if (ref.isPresent())
        {
            refreshTokenRepository.delete(ref.get());
        }
    
        userRepository.delete(user);
    }

    public List<UserResponseDTO> getAllUsers()
    {
        return userMapper.entityToDto(userRepository.findAll());
    }

    public User retriveUserById(Long userId)
    {
        return userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User Not found"));
    }

    public List<UserSearchResponseDTO> searchByUsername(UserSearchRequestDTO searched)
    {
        List<User> users = userRepository.findByUsernameContainingIgnoreCase(searched.searchTerm());
        
        return userMapper.searchedUsersEntityToDto(users);
    }
}
