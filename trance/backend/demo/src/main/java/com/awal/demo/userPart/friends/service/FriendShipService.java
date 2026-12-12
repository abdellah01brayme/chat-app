package com.awal.demo.userPart.friends.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.awal.demo.userPart.enums.FriendshipStatus;
import com.awal.demo.userPart.enums.RelationShipStatus;
import com.awal.demo.userPart.exeptions.FriendshipNotFoundException;
import com.awal.demo.userPart.exeptions.InvalidFriendshipStatusException;
import com.awal.demo.userPart.exeptions.InvalidRequestExeption;
import com.awal.demo.userPart.exeptions.RequestAlredyExistExeption;
import com.awal.demo.userPart.exeptions.UnauthorizedFriendshipActionException;
import com.awal.demo.userPart.friends.dto.mapper.FriendMapper;
import com.awal.demo.userPart.friends.dto.request.FriendHandleRequestDTO;
import com.awal.demo.userPart.friends.dto.request.FriendRequestDTO;
import com.awal.demo.userPart.friends.dto.response.AllfriendResponseDTO;
import com.awal.demo.userPart.friends.dto.response.FriendResponseDTO;
import com.awal.demo.userPart.friends.model.Friendships;
import com.awal.demo.userPart.friends.repository.FriendshipRepository;
import com.awal.demo.userPart.users.dto.response.VisitedUserProfileDTO;
import com.awal.demo.userPart.users.model.User;
import com.awal.demo.userPart.users.service.UserService;

import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

@Service
@Validated
public class FriendShipService {
    private final FriendMapper mapper;
    final private FriendshipRepository friendshipRepository;
    final private UserService userService;

    public FriendShipService(FriendshipRepository friendshipRepository, FriendMapper mapper, UserService userService) {
        this.friendshipRepository = friendshipRepository;
        this.mapper = mapper;
        this.userService = userService;
    }

    @Transactional
    public FriendResponseDTO addFriendRequest(FriendRequestDTO receiverDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User sender = (User) authentication.getPrincipal();

        if (sender.getId().equals(receiverDto.receiverId()))
            throw new InvalidRequestExeption("Invalid request");

        User receiver = userService.retriveUserById(receiverDto.receiverId());

        Optional<Friendships> existRequest = friendshipRepository.findBySenderAndReceiver(receiver, sender);
        Friendships friendships;

        if (friendshipRepository.existsBySenderAndReceiver(sender, receiver))
            throw new RequestAlredyExistExeption("Invalid request");
        else if (existRequest.isPresent())// if the receiver sent request too
        {
            friendships = existRequest.get();
            if (friendships.getStatus() == FriendshipStatus.ACCEPTED)
                throw new RequestAlredyExistExeption("Already friends");
            friendships.setStatus(FriendshipStatus.ACCEPTED);
        } else {
            friendships = new Friendships();

            friendships.setSender(sender);
            friendships.setReceiver(receiver);
            friendships.setStatus(FriendshipStatus.PENDING);
            friendships.generateUniquePair(sender.getId(), receiver.getId());
        }
        return mapper.entityToDto(friendshipRepository.save(friendships));
    }

    @Transactional
    public FriendResponseDTO acceptFriendRequest(FriendHandleRequestDTO request) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Friendships record = friendshipRepository.findById(request.friendshipId())
                .orElseThrow(() -> new FriendshipNotFoundException("Friendship not found"));
        if (!record.getReceiver().getId().equals(currentUser.getId()))
            throw new UnauthorizedFriendshipActionException("Unauthorized Action");
        if (record.getStatus() != FriendshipStatus.PENDING)
            throw new InvalidFriendshipStatusException("Friendship status is not pending");

        record.setStatus(FriendshipStatus.ACCEPTED);

        return mapper.entityToDto(record);
    }

    @Transactional
    public void rejectFriendRequest(FriendHandleRequestDTO request) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Friendships record = friendshipRepository.findById(request.friendshipId())
                .orElseThrow(() -> new FriendshipNotFoundException("Friendship not found"));
        if (!record.getReceiver().getId().equals(currentUser.getId()))
            throw new UnauthorizedFriendshipActionException("Unauthorized Action");
        if (record.getStatus() != FriendshipStatus.PENDING)
            throw new InvalidFriendshipStatusException("Friendship status is not pending");

        friendshipRepository.delete(record);
    }

    @Transactional
    public void cancelFriendRequest(FriendHandleRequestDTO request) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Friendships record = friendshipRepository.findById(request.friendshipId())
                .orElseThrow(() -> new FriendshipNotFoundException("Friendship not found"));
        if (!record.getSender().getId().equals(currentUser.getId()))
            throw new UnauthorizedFriendshipActionException("Unauthorized Action");
        if (record.getStatus() != FriendshipStatus.PENDING)
            throw new InvalidFriendshipStatusException("Friendship status is not pending");

        friendshipRepository.delete(record);
    }

    @Transactional
    public void unfriendRequest(FriendHandleRequestDTO request) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Friendships record = friendshipRepository.findById(request.friendshipId())
                .orElseThrow(() -> new FriendshipNotFoundException("Friendship not found"));
        if (!record.getSender().getId().equals(currentUser.getId())
                && !record.getReceiver().getId().equals(currentUser.getId()))
            throw new UnauthorizedFriendshipActionException("Unauthorized Action");
        if (record.getStatus() != FriendshipStatus.ACCEPTED)
            throw new InvalidFriendshipStatusException("Friendship status is not accepted");

        friendshipRepository.delete(record);
    }

    public VisitedUserProfileDTO getVisitedUserProfile(@NotNull Long id) {
        RelationShipStatus status;
        Friendships friendshipsRecord = null;
        User user = userService.retriveUserById(id);
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        // in case if he search for himself
        if (user.getId().equals(currentUser.getId())) {
            return mapper.entityToDto(user, null, RelationShipStatus.SELF);
        }

        Optional<Friendships> friendshipsAsRecived = friendshipRepository.findBySenderAndReceiver(user, currentUser);
        Optional<Friendships> friendshipsAsSender = friendshipRepository.findBySenderAndReceiver(currentUser, user);

        if (friendshipsAsRecived.isPresent() && friendshipsAsRecived.get().getStatus() == FriendshipStatus.PENDING) {
            status = RelationShipStatus.PENDING_RECEIVED;
            friendshipsRecord = friendshipsAsRecived.get();
        } else if (friendshipsAsSender.isPresent()
                && friendshipsAsSender.get().getStatus() == FriendshipStatus.PENDING) {
            status = RelationShipStatus.PENDING_SENT;
            friendshipsRecord = friendshipsAsSender.get();
        } else if (friendshipsAsSender.isPresent()
                && friendshipsAsSender.get().getStatus() == FriendshipStatus.ACCEPTED) {
            status = RelationShipStatus.ACCEPTED;
            friendshipsRecord = friendshipsAsSender.get();
        } else if ((friendshipsAsRecived.isPresent()
                && friendshipsAsRecived.get().getStatus() == FriendshipStatus.ACCEPTED)) {
            status = RelationShipStatus.ACCEPTED;
            friendshipsRecord = friendshipsAsRecived.get();
        } else
            status = RelationShipStatus.NONE;

        return mapper.entityToDto(user, friendshipsRecord, status);
    }

    public List<AllfriendResponseDTO> getAllFriends() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        List<Friendships> sentFriendships = friendshipRepository.findBySenderAndStatus(currentUser,
                FriendshipStatus.ACCEPTED);
        List<Friendships> receivedFriendships = friendshipRepository.findByReceiverAndStatus(currentUser,
                FriendshipStatus.ACCEPTED);

        return mapper.entityToDto(sentFriendships, receivedFriendships);
    }
}
