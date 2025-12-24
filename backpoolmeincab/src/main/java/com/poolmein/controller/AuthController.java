package com.poolmein.controller;

import com.poolmein.model.MessageResponse;
import com.poolmein.model.User;
import com.poolmein.repository.UserRepository;
import com.poolmein.service.AuthService;
import com.poolmein.util.FileUploadUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;





@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {
    "http://127.0.0.1:5500", 
    "http://localhost:5500", 
    "http://192.168.89.247:5500"  // Replace with your computer's IP address
}) // Ensuring CORS is enabled for frontend
public class AuthController {
    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;
   
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestParam("user") String userJson,
                                          @RequestParam("profilePicture") MultipartFile profilePicture) {
        try {
            User user = new ObjectMapper().readValue(userJson, User.class);
    
            // Handle profile picture upload
            String fileName = StringUtils.cleanPath(profilePicture.getOriginalFilename());
            String userUploadDir = "C:/Users/PC/Documents/laboopshyd/poolmein/src/main/resources/static/user-photos/" + user.getUserId();
            FileUploadUtil.saveFile(userUploadDir, fileName, profilePicture);
            user.setProfilePictureUrl("/user-photos/" + user.getUserId() + "/" + fileName);
    
            userRepository.save(user);
            return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new MessageResponse("Error: " + e.getMessage()));
        }
    }
    

    @PostMapping("/login")
    public ResponseEntity<User> loginUser(@RequestBody User user) {
        User authenticatedUser = authService.authenticateUser(user.getUserId(), user.getPassword());
        if (authenticatedUser != null) {
            return ResponseEntity.ok(authenticatedUser);
        } else {
            return ResponseEntity.status(401).body(null);
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable String userId) {
        User user = authService.getUserById(userId);
        return ResponseEntity.ok(user);
    }
}
