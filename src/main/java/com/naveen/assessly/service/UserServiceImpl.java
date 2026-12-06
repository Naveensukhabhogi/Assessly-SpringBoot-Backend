
package com.naveen.assessly.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.naveen.assessly.entity.Role;
import com.naveen.assessly.entity.User;
import com.naveen.assessly.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(User user) {

        // Validate name
        if (user.getFullName() == null ||
                user.getFullName().isBlank()) {

            throw new RuntimeException("Full name is required");
        }

        // Validate email
        if (user.getEmail() == null ||
                user.getEmail().isBlank() ||
                !user.getEmail().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            throw new RuntimeException("Enter a valid email address");
        }

        // Validate password
        if (user.getPassword() == null ||
                user.getPassword().length() < 8) {

            throw new RuntimeException(
                    "Password must contain at least 8 characters");
        }

        // Check duplicate email
        if (userRepository.findByEmail(user.getEmail().trim())
                .isPresent()) {

            throw new RuntimeException("Email already registered");
        }

        // Set clean values
        user.setFullName(user.getFullName().trim());
        user.setEmail(user.getEmail().trim().toLowerCase());

        // Public registration always creates STUDENT
        user.setRole(Role.STUDENT);

        // Encode password
        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        user.setEnabled(true);

        return userRepository.save(user);
    }

    @Override
    public User login(String email, String password) {

        User user = userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() ->
                new RuntimeException("Invalid email or password")
        );

        if (!user.isEnabled()) {
            throw new RuntimeException("User account is disabled");
        }

        if (!passwordEncoder.matches(
                password,
                user.getPassword())) {

            throw new RuntimeException(
                    "Invalid email or password"
            );
        }

        return user;
    }
}
