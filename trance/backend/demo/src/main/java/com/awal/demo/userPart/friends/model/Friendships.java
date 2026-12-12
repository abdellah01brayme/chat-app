
package com.awal.demo.userPart.friends.model;

import java.time.Instant;

import com.awal.demo.userPart.enums.FriendshipStatus;
import com.awal.demo.userPart.users.model.User;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "friendships")

public class Friendships {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FriendshipStatus status = FriendshipStatus.PENDING;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(unique = true, nullable = false)
    private String uniquePair;


    public void generateUniquePair(Long id1, Long id2)
    {
        Long low = Math.min(id2, id1);
        Long high = Math.max(id1, id2);

        uniquePair = Long.toString(low) + ":" + Long.toString(high);
    }

    @PrePersist
    public void onCreate() {
        createdAt = Instant.now();

        if (status == null)
            status = FriendshipStatus.PENDING;
    }
}
