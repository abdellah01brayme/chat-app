package com.awal.demo.conversations.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import com.awal.demo.userPart.users.model.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "messages",
    indexes = @Index(name = "idx_message_cnvr_id", columnList = "conversation_id, created_at")
)
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;


    @Setter(AccessLevel.NONE)
    @Column(length = 2000, nullable = false)
    private String content;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Message(Conversation conversation, User sender, String content){
        this.conversation = conversation;
        this.sender = sender;
        this.content = content.trim();
    }

    void setContent(String content){
        this.content = content.trim();
    }
}
