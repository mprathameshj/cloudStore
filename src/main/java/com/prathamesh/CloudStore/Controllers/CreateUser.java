package com.prathamesh.CloudStore.Controllers;

import com.prathamesh.CloudStore.Entity.AppUser;
import com.prathamesh.CloudStore.Model.UserSignUpData;
import com.prathamesh.CloudStore.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class CreateUser {

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    UserRepository userRepository;

    @PostMapping("/auth/signup")
    public String signup(@RequestBody UserSignUpData data) {

        AppUser user=new AppUser();

        user.setUsername(data.getUsername());
        user.setPassword(passwordEncoder.encode(data.getPassword()));
        userRepository.save(user);
        return "User registered successfully!";
    }


}
