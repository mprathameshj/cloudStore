package com.prathamesh.CloudStore.Controllers;


import com.prathamesh.CloudStore.Component.JwtUtil;
import com.prathamesh.CloudStore.Entity.AppUser;
import com.prathamesh.CloudStore.Model.UserSignUpData;
import com.prathamesh.CloudStore.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {



    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;



    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserSignUpData loginData) {
        try {
            // 1. Authenticate username/password
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginData.getUsername(),
                            loginData.getPassword()
                    )
            );

            // 2. If success, fetch user from DB
            AppUser user = userRepository.findByUsername(loginData.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // 3. Generate JWT (better to store userId instead of username)
            String token = jwtUtil.generateToken(user.getUsername(),user.getUserId());

            // 4. Return token
            return ResponseEntity.ok(token);

        } catch (Exception e) {
            return ResponseEntity.status(401).body(e.toString());
        }
    }
    }

