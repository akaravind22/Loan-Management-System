package com.loan.controller;

import com.loan.model.User;
import com.loan.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for customer/user management.
 * Maps to the original Staff.registerCustomer(), Staff.viewAllCustomers(),
 * Staff.viewCustomerProfile(), and Admin.viewAllCustomers().
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * POST /api/users/register
     * Registers a new customer – mirrors Staff.registerCustomer()
     */
    @PostMapping("/register")
    public ResponseEntity<User> registerUser(@RequestBody User request) {
        User created = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * GET /api/users
     * Lists all customers – mirrors Admin.viewAllCustomers() & Staff.viewAllCustomers()
     */
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * GET /api/users/{userId}
     * Gets full customer profile – mirrors Staff.viewCustomerProfile()
     */
    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable String userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }
}
