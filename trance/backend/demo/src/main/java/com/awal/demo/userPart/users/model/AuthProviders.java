// package com.awal.demo.userPart.users.model;

// import java.time.Instant;

// import com.awal.demo.userPart.enums.FriendshipStatus;
// import com.awal.demo.userPart.users.model.User;

// import jakarta.persistence.Column;
// import jakarta.persistence.Entity;
// import jakarta.persistence.FetchType;
// import jakarta.persistence.GeneratedValue;
// import jakarta.persistence.GenerationType;
// import jakarta.persistence.Id;
// import jakarta.persistence.JoinColumn;
// import jakarta.persistence.OneToOne;
// import jakarta.persistence.PrePersist;
// import jakarta.persistence.Table;
// import jakarta.persistence.UniqueConstraint;
// import lombok.Getter;
// import lombok.NoArgsConstructor;
// import lombok.Setter;

// @Entity
// @Table(name = "auth_providers", 
//     uniqueConstraints = @UniqueConstraint(columnNames = {"provider, provider_user_id"}))
// @Setter
// @Getter
// @NoArgsConstructor
// public class AuthProviders {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Long id;

//     @OneToOne(fetch = FetchType.LAZY)
//     @JoinColumn(name = "user_id", nullable = false, unique = true)
//     private User userId;

//     @Column(name = "provider", nullable = false)
//     private String provider;

//     @Column(name = "provider_user_id", nullable = false)
//     private String providerUserId;

//     @Column(nullable = false, updatable = false)
//     private Instant createdAt;
    
//     @PrePersist
//     public void onCreate() {
//         createdAt = Instant.now();
//     }
// }
