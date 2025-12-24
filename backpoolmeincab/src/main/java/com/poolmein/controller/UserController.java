package com.poolmein.controller;

import com.poolmein.model.Trip;
import com.poolmein.model.User;
import com.poolmein.service.TripService;
import com.poolmein.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = {
    "http://127.0.0.1:5500", 
    "http://localhost:5500", 
    "http://192.168.89.247:5500"  // Replace with your computer's IP address
}) // Ensuring CORS is enabled for frontend
public class UserController {
    @Autowired
    private UserService userService;
    
    @Autowired
    private TripService tripservice;



    @CrossOrigin(origins = {
        "http://127.0.0.1:5500", 
        "http://localhost:5500", 
        "http://192.168.89.247:5500"  // Replace with your computer's IP address
    }) // Ensuring CORS is enabled for frontend
    @GetMapping("/{userId}")
public ResponseEntity<User> getUserByUserId(@PathVariable String userId) {
    User user = userService.findByUserId(userId);
    if (user == null) {
        return ResponseEntity.status(404).body(null);
    }
    return ResponseEntity.ok(user);
}

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/id/{id}")
    public User getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }


}
