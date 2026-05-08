
package com.example.demo.controller;

import com.example.demo.dto.AuthRequest;
import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.UserDto;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

 private  UserService userService;

 @PostMapping("/register")
 public ResponseEntity<AuthResponse> register(@Valid @RequestBody UserDto request) {
     return ResponseEntity.ok(userService.register(request));
 }

 @PostMapping("/login")
 public ResponseEntity<AuthResponse> authenticate(@Valid @RequestBody AuthRequest request) {
     return ResponseEntity.ok(userService.authenticate(request));
 }
}

