package com.ahmed.UserManagement.customDetails;

import org.springframework.stereotype.Service;
import com.ahmed.UserManagement.repositories.userRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final userRepository userRepository;

    public CustomUserDetailsService(userRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {
        return this.userRepository
                .findByUserName(username)
                .map(CustomUserDetails::buildDetails)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}