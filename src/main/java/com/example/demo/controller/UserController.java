
package com.example.demo.controller;

import com.example.demo.dto.UserDto;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

@Autowired
 private  UserService userService;

 @GetMapping
 public ResponseEntity<List<UserDto>> getAllUsers() {
     return ResponseEntity.ok(userService.getAllUsers());
 }

 @GetMapping("/{id}")
 public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
     return ResponseEntity.ok(userService.getUserById(id));
 }

 @PostMapping
 @PreAuthorize("hasRole('ADMIN')")
 public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto request) {
     return ResponseEntity.ok(userService.createUser(request));
 }

 @PutMapping("/{id}")
 @PreAuthorize("hasRole('ADMIN')")
 public ResponseEntity<UserDto> updateUser(@PathVariable Long id, @Valid @RequestBody UserDto request) {
     return ResponseEntity.ok(userService.updateUser(id, request));
 }

 @DeleteMapping("/{id}")
 @PreAuthorize("hasRole('ADMIN')")
 public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
     userService.deleteUser(id);
     return ResponseEntity.noContent().build();
 }
}

