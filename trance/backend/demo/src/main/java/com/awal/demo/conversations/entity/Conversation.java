package com.awal.demo.conversations.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

import com.awal.demo.userPart.users.model.User;

@Getter
@NoArgsConstructor()
@Entity
@Table(
    name = "conversations",
    indexes = {
        @Index(name = "idx_cnvr_user_a_updated_at", columnList = "user_a, updated_at"),
        @Index(name = "idx_cnvr_user_b_updated_at", columnList = "user_b, updated_at")
    }
)
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_a", nullable = false)
    private User userA;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_b", nullable = false)
    private User userB;
    
    // unique conversation for userA and userB (lowUserId:HightUserId)
    @Column(name = "direct_pair_key", length = 64, nullable = false, unique = true)
    private String directPairKey;


    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate(){
        this.updatedAt = Instant.now();
    }
    
    public void touch() {
        this.updatedAt = Instant.now();
    }

    public Conversation(User user1, User user2){
        if (user1 == null || user2 == null)
            throw new IllegalArgumentException("Both user are required.");
        if (user1.getId().equals(user2.getId()))
            throw new IllegalArgumentException("Conversation need tow different users.");
        this.userA = user1;
        this.userB = user2;
        this.directPairKey = createDirectPairKey(user1.getId(), user2.getId());
    }

    public boolean userInConversation(Long userId){
        return this.userA.getId().equals(userId) || this.userB.getId().equals(userId);
    }

    //(lowUserId:HightUserId)
    public static String createDirectPairKey(Long id1, Long id2){
        return Math.min(id1, id2) + ":" + Math.max(id1, id2);
    }


}
