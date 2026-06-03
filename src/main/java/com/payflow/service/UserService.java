package com.payflow.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.payflow.entity.User;
import com.payflow.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    // At startup, Spring creates a UserRepository bean and injects it here because of @Autowired.
    @Autowired
    private UserRepository userRepository;

    public User registerUser(User user) {
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByUpiId(String upiId) {
        return userRepository.findByUpiId(upiId);
    }

    public List<User> findUsersWithBalanceAbove(Double amount) {
        return userRepository.findUsersWithBalanceAbove(amount);
    }
}
