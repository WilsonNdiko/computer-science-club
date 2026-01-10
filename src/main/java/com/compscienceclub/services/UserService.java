package com.compscienceclub.services;

import com.compscienceclub.models.User;
import com.compscienceclub.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public com.compscienceclub.models.User register(String name, String email, String rawPassword) {
        if (userRepository.findByUsername(email).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        com.compscienceclub.models.User user = new com.compscienceclub.models.User();
        user.setUsername(email);
        user.setFullName(name);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole("USER");
        return userRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        com.compscienceclub.models.User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole())
                .build();
    }
}
