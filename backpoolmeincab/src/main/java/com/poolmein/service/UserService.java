package com.poolmein.service;

import com.poolmein.model.User;
import com.poolmein.model.UserType;
import com.poolmein.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User findByUserId(String userId) {
        return userRepository.findByUserId(userId);
    }

    
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User findAvailableDriver() {
        // Logic to find an available driver
        List<User> drivers = userRepository.findByUserType(UserType.DRIVER);
        for (User driver : drivers) {
            if (driver.getTravelId() == null) { // Assuming an available driver has no current travel ID
                return driver;
            }
        }
        return null;
}
}
