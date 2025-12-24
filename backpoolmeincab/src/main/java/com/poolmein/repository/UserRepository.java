package com.poolmein.repository;

import com.poolmein.model.User;
import com.poolmein.model.UserType;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByUserId(String userId);
    List<User> findByUserType(UserType userType);
}
