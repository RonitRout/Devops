
package com.example.demo.service;

import com.example.demo.dto.AuthRequest;
import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.UserDto;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

 private  UserRepository userRepository;
 private  PasswordEncoder passwordEncoder;
 private  JwtService jwtService;
 private  AuthenticationManager authenticationManager;

 @Override
 public User loadUserByUsername(String email) throws UsernameNotFoundException {
     return userRepository.findByEmail(email)
             .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
 }

 public AuthResponse register(UserDto request) {
     if (userRepository.existsByEmail(request.getEmail())) {
         throw new RuntimeException("Email already exists");
     }

     User user = new User();
            user .setName(request.getName());
            user .setEmail(request.getEmail());
            user .setPassword(passwordEncoder.encode(request.getPassword()));
            user .setRole(User.Role.USER);
            

     userRepository.save(user);
     String token = jwtService.generateToken(user);

     return AuthResponse.builder()
             .token(token)
             .id(user.getId())
             .email(user.getEmail())
             .role(user.getRole().name())
             .build();
 }

 public AuthResponse authenticate(AuthRequest request) {
     authenticationManager.authenticate(
             new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
     );

     User user = userRepository.findByEmail(request.getEmail())
             .orElseThrow(() -> new UsernameNotFoundException("User not found"));

     String token = jwtService.generateToken(user);

     return AuthResponse.builder()
             .token(token)
             .id(user.getId())
             .email(user.getEmail())
             .role(user.getRole().name())
             .build();
 }

 // CRUD Operations
 public List<UserDto> getAllUsers() {
     return userRepository.findAll().stream()
             .map(this::mapToDto)
             .collect(Collectors.toList());
 }

 public UserDto getUserById(Long id) {
     User user = userRepository.findById(id)
             .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
     return mapToDto(user);
 }

 public UserDto createUser(UserDto request) {
     if (userRepository.existsByEmail(request.getEmail())) {
         throw new RuntimeException("Email already exists");
     }

     User user = User.builder()
             .name(request.getName())
             .email(request.getEmail())
             .passcode(passwordEncoder.encode(request.getPassword()))
             .role(request.getRole() != null ? User.Role.valueOf(request.getRole()) : User.Role.USER)
             .build();

     user = userRepository.save(user);
     return mapToDto(user);
 }

 public UserDto updateUser(Long id, UserDto request) {
     User user = userRepository.findById(id)
             .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

     user.setName(request.getName());
     user.setEmail(request.getEmail());
     
     if (request.getPassword() != null && !request.getPassword().isEmpty()) {
         user.setPassword(passwordEncoder.encode(request.getPassword()));
     }
     
     if (request.getRole() != null) {
         user.setRole(User.Role.valueOf(request.getRole()));
     }

     user = userRepository.save(user);
     return mapToDto(user);
 }

 public void deleteUser(Long id) {
     if (!userRepository.existsById(id)) {
         throw new RuntimeException("User not found with id: " + id);
     }
     userRepository.deleteById(id);
 }

 private UserDto mapToDto(User user) {
     return UserDto.builder()
             .id(user.getId())
             .name(user.getName())
             .email(user.getEmail())
             .role(user.getRole().name())
             .build();
 }
}

