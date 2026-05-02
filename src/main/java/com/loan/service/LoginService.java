package com.loan.service;

import com.loan.exception.InvalidLoginException;
import com.loan.model.User;
import com.loan.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final UserRepository userRepo;

    public LoginService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public User authenticate(String username, String password) {
        return userRepo.findByUsernameAndPassword(username, password)
                .orElseThrow(() -> new InvalidLoginException("Invalid username or password"));
    }
}
