package com.awal.demo.userPart.users.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.awal.demo.userPart.users.dto.request.UpdateUserRequestDTO;
import com.awal.demo.userPart.users.dto.request.UserSearchRequestDTO;
import com.awal.demo.userPart.users.dto.response.UserResponseDTO;
import com.awal.demo.userPart.users.dto.response.UserSearchResponseDTO;
import com.awal.demo.userPart.users.model.User;
import com.awal.demo.userPart.users.service.UserService;

import jakarta.validation.Valid;


@Validated 
@RestController 
@RequestMapping("/api/users")
public class UserController 
{
    final private UserService userService;

    public UserController(UserService userService)
    {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> profile(Authentication authentication)
    {
        String email = authentication.getName();
        return ResponseEntity.ok(userService.getProfile(email));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> requestUserById(@PathVariable Long id)
    {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PutMapping("/update")
    public ResponseEntity<UserResponseDTO> updateUser(@AuthenticationPrincipal User principal,@Valid @RequestBody UpdateUserRequestDTO userDto)
    {
        return ResponseEntity.ok(userService.updateUser(principal.getId(),userDto));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id)
    {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDTO>> getUsers()
    {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserSearchResponseDTO>> search(@Valid @ModelAttribute UserSearchRequestDTO searched)
    {
        return ResponseEntity.ok(userService.searchByUsername(searched));
    }
}
