package com.ahmed.UserManagement.customDetails;

import com.ahmed.UserManagement.entities.AppUser;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

public class CustomUserDetails {

    public static UserDetails buildDetails(AppUser user) {
        return User.builder()
                .username(user.getUserName())
                .password(user.getPassword())
                // .roles(user.getUser_Roles()
                // .stream()
                // .map(userRoles -> userRoles.getRoles().getName())
                // .toArray(String[]::new))
                .authorities(user.getUser_roles()
                        .stream()
                        .map(userRoles -> userRoles.getRoles().getName())
                        .toArray(String[]::new))
                .build();
    }
}