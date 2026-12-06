
package com.naveen.assessly.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.naveen.assessly.dto.LoginRequest;
import com.naveen.assessly.dto.UserResponse;
import com.naveen.assessly.entity.User;
import com.naveen.assessly.security.JwtService;
import com.naveen.assessly.service.UserService;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    public UserController(
            UserService userService,
            JwtService jwtService) {

        this.userService = userService;
        this.jwtService = jwtService;
    }

    // =========================
    // REGISTER
    // =========================

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {

        User savedUser = userService.register(user);

        UserResponse userResponse =
                new UserResponse(savedUser);

        return ResponseEntity.ok(userResponse);
    }

    // =========================
    // LOGIN WITH VALIDATION
    // =========================

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest loginRequest) {

        User user = userService.login(
                loginRequest.getEmail(),
                loginRequest.getPassword()
        );

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        UserResponse userResponse =
                new UserResponse(user);

        Map<String, Object> response = new HashMap<>();

        response.put("token", token);
        response.put("user", userResponse);

        return ResponseEntity.ok(response);
    }
}
