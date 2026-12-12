package com.awal.demo.userPart.friends.dto.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.awal.demo.userPart.auth.dto.request.RegisterRequestDTO;
import com.awal.demo.userPart.auth.model.RefreshTokens;
import com.awal.demo.userPart.auth.dto.response.AuthResponseDTO;
import com.awal.demo.userPart.enums.RelationShipStatus;
import com.awal.demo.userPart.friends.dto.response.AllfriendResponseDTO;
import com.awal.demo.userPart.friends.dto.response.FriendResponseDTO;
import com.awal.demo.userPart.friends.model.Friendships;
import com.awal.demo.userPart.users.dto.request.UserSearchRequestDTO;
import com.awal.demo.userPart.users.dto.response.UserResponseDTO;
import com.awal.demo.userPart.users.dto.response.UserSearchResponseDTO;
import com.awal.demo.userPart.users.dto.response.VisitedUserProfileDTO;
import com.awal.demo.userPart.users.model.User;

@Component
public class FriendMapper {

    public User toEntity(RegisterRequestDTO dto) {
        User user = new User();

        user.setName(dto.name());
        user.setDisplayUsername(dto.username());
        user.setEmail(dto.email());
        user.setPassword(dto.password());
        user.setBio(dto.bio());
        return user;
    }

    public UserResponseDTO entityToDto(User user) {
        return new UserResponseDTO(user.getId(),
                user.getName(),
                user.getDisplayUsername(),
                user.getEmail(),
                user.getRole().toString(),
                user.getProfilePicture(),
                user.getBio());
    }

    public FriendResponseDTO entityToDto(Friendships response) {
        return new FriendResponseDTO(response.getId(), response.getSender().getId(), response.getReceiver().getId(),
                response.getStatus(), response.getCreatedAt());
    }

    public List<UserResponseDTO> entityToDto(List<User> users) {
        List<UserResponseDTO> usersDto = new ArrayList<>();
        for (User user : users) {
            usersDto.add(new UserResponseDTO(user.getId(),
                    user.getName(), user.getDisplayUsername(),
                    user.getEmail(), user.getRole().toString(),
                    user.getProfilePicture(), user.getBio()));
        }

        return usersDto;
    }

    public List<AllfriendResponseDTO> entityToDto(List<Friendships> sentFriendships,
            List<Friendships> receivedFriendships) {
        List<AllfriendResponseDTO> allFriendDto = new ArrayList<>();

        for (Friendships friendship : sentFriendships) {
            allFriendDto.add(new AllfriendResponseDTO(friendship.getReceiver().getId(),
                    friendship.getReceiver().getName(),
                    friendship.getReceiver().getDisplayUsername(),
                    friendship.getReceiver().getProfilePicture()));
        }

        for (Friendships friendship : receivedFriendships) {
            allFriendDto.add(new AllfriendResponseDTO(friendship.getSender().getId(),
                    friendship.getSender().getName(),
                    friendship.getSender().getDisplayUsername(),
                    friendship.getSender().getProfilePicture()));
        }
        return allFriendDto;
    }

    public AuthResponseDTO entityToDto(String accessToken, RefreshTokens reftoken) {
        return new AuthResponseDTO(accessToken, reftoken.getRefreshToken());
    }

    public VisitedUserProfileDTO entityToDto(User user, Friendships friendships, RelationShipStatus status) {
        return new VisitedUserProfileDTO(
                user.getId(),
                user.getName(),
                user.getDisplayUsername(),
                user.getBio(),
                user.getProfilePicture(),
                friendships.getId(),
                status);
    }

    public List<UserSearchResponseDTO> searchedUsersEntityToDto(List<User> users) {
        List<UserSearchResponseDTO> usersDto = new ArrayList<>();

        for (User user : users) {
            usersDto.add(new UserSearchResponseDTO(user.getId(), user.getName()));
        }
        return usersDto;
    }
}
