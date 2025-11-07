package com.chatapp.chat_backend.controller;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.chatapp.chat_backend.dto.LoginResponse;
import com.chatapp.chat_backend.dto.Loginrequest;
import com.chatapp.chat_backend.dto.RegisterRequest;
import com.chatapp.chat_backend.entity.User;
import com.chatapp.chat_backend.repository.UserRepository;
import com.chatapp.chat_backend.security.JwtUtil;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder=new BCryptPasswordEncoder();

    @PostMapping("/resister")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request){
        if(userRepository.existsByEmail(request.getEmail())){
            return ResponseEntity.badRequest().body("email already exists");
        }
        if(userRepository.existsByUsername(request.getUsername())){
            return ResponseEntity.badRequest().body("username already exists");
        }

        User user=User.builder()
                    .username(request.getUsername())
                    .email(request.getEmail())
                    .password(request.getPassword())
                    .online(false)
                    .role("ROLE_USER")
                    .build();

        userRepository.save(user);
        return ResponseEntity.ok("User Registered Succesfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Loginrequest request){

        Optional<User> userOpt=userRepository.findByEmail(request.getEmail());
        if(userOpt.isEmpty()){
            return ResponseEntity.status(401).body("Invalid Username");
        }
        User user=userOpt.get();
        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            return ResponseEntity.status(401).body("Password Incorrect");
        }

        String token=jwtUtil.generateToken(user);
        return ResponseEntity.ok(new LoginResponse(token,user.getUsername()));
    }
    
}
