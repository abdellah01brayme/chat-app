package com.awal.demo.userPart.friends.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.awal.demo.userPart.friends.dto.request.FriendHandleRequestDTO;
import com.awal.demo.userPart.friends.dto.request.FriendRequestDTO;
import com.awal.demo.userPart.friends.dto.response.AllfriendResponseDTO;
import com.awal.demo.userPart.friends.dto.response.FriendResponseDTO;
import com.awal.demo.userPart.friends.service.FriendShipService;
import com.awal.demo.userPart.users.dto.response.VisitedUserProfileDTO;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/friends")
public class FriendsController {

    private final FriendShipService friendShipService;

    public FriendsController(FriendShipService friendShipService) {
        this.friendShipService = friendShipService;
    }

    @PostMapping("/add")
    public ResponseEntity<FriendResponseDTO> addFriend(@Valid @RequestBody FriendRequestDTO request) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(friendShipService.addFriendRequest(request));
    }

    @PostMapping("/accept")
    public ResponseEntity<FriendResponseDTO> acceptFriend(@Valid @RequestBody FriendHandleRequestDTO request) {

        return ResponseEntity.ok(friendShipService.acceptFriendRequest(request));
    }

    @PostMapping("/reject")
    public ResponseEntity<Void> rejectFriend(@Valid @RequestBody FriendHandleRequestDTO request) 
    {
        friendShipService.rejectFriendRequest(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/cancel")
    public ResponseEntity<Void> cancelFriendRequest(@Valid @RequestBody FriendHandleRequestDTO request) 
    {
        friendShipService.cancelFriendRequest(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/unfriend")
    public ResponseEntity<Void> unFriendRequest(@Valid @RequestBody FriendHandleRequestDTO request) 
    {
        friendShipService.unfriendRequest(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<VisitedUserProfileDTO> getVisitedProfile(@PathVariable Long id)
    {
        return ResponseEntity.ok(friendShipService.getVisitedUserProfile(id));
    }
    
    @GetMapping("/all")
    public ResponseEntity<List<AllfriendResponseDTO>> getAllFriends() 
    {
        return ResponseEntity.ok(friendShipService.getAllFriends());
    }

}
