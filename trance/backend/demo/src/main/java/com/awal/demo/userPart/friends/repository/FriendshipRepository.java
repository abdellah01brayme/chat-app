package com.awal.demo.userPart.friends.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.awal.demo.userPart.enums.FriendshipStatus;
import com.awal.demo.userPart.friends.model.Friendships;
import com.awal.demo.userPart.users.model.User;

public interface FriendshipRepository extends JpaRepository<Friendships, Long> {
    boolean existsBySenderAndReceiver(User sender, User receiver);

    Optional<Friendships> findBySenderAndReceiver(User sender, User receiver);

    List<Friendships> findBySenderAndStatus(User sender, FriendshipStatus status);

    List<Friendships> findByReceiverAndStatus(User receiver, FriendshipStatus status);

}
