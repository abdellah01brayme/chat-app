package com.example.chat.conversation.model;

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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Setter
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
    name = "conversation_members",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_conversation_members_conv_user",
            columnNames = {"conversation_id", "user_id"}
        )
    },
    indexes = {
        @Index(name = "idx_conversation_members_user_id", columnList = "user_id")
    }
)
public class ConversationMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @Column(name = "user_id", nullable = false)
    private Long user;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    public ConversationMember(Conversation conversation, Long userId) {
        this.conversation = conversation;
        this.userId = userId;
    }

    @PrePersist
    protected void onCreate() {
        this.joinedAt = Instant.now();
    }
}
