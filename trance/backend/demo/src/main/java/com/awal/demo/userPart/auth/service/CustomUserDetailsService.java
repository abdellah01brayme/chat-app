package com.awal.demo.userPart.auth.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.awal.demo.userPart.users.repository.UserRepository;

@Service 
public class CustomUserDetailsService implements UserDetailsService {
    
    final private UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository)
    {
        this.userRepository = userRepository;
    }

    @Override 
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException
    {
        return userRepository.findUserByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User Not found"));
    }

    public UserDetails loadUserByUserId(Long id) throws UsernameNotFoundException
    {
        return userRepository.findById(id).orElseThrow(() -> new UsernameNotFoundException("User Not found"));
    }
}
