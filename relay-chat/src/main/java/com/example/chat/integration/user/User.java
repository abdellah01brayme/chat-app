package com.example.chat.integration.user;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Authenticated user principal contract consumed via @AuthenticationPrincipal User currentUser.
 * Replace or map to your teammate's Spring Security UserDetails implementation during integration.
 */
@Getter
public class User implements UserDetails {

    private final Long id;
    private final String username;
    private final String email;
    private final String displayName;
    private final Collection<? extends GrantedAuthority> authorities;

    public User(Long id, String username, String email, String displayName) {
        this(id, username, email, displayName, Collections.emptyList());
    }

    public User(
        Long id,
        String username,
        String email,
        String displayName,
        Collection<? extends GrantedAuthority> authorities
    ) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.displayName = displayName;
        this.authorities = authorities == null ? Collections.emptyList() : List.copyOf(authorities);
    }

    @Override
    public String getPassword() {
        return null;
    }
}
