package com.loan.service;

import com.loan.engine.IdGenerators;
import com.loan.engine.Validator;
import com.loan.exception.BadRequestException;
import com.loan.exception.ResourceNotFoundException;
import com.loan.model.User;
import com.loan.repository.UserRepository;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepo;
    private final IdGenerators idGen;

    public UserService(UserRepository userRepo, IdGenerators idGen) {
        this.userRepo = userRepo;
        this.idGen = idGen;
    }

    /**
     * Registers a new customer.
     * Replicates all validation from Staff.registerCustomer() and the original Validator.
     */
    public User registerUser(User request) {
        // --- Name ---
        if (!Validator.isValidName(request.getName())) {
            throw new BadRequestException("Name must contain only letters and spaces.");
        }

        // --- Email ---
        if (!Validator.isValidEmail(request.getEmail())) {
            throw new BadRequestException("Invalid email format (e.g. user@example.com).");
        }
        if (userRepo.existsByEmail(request.getEmail())) {
            throw new BadRequestException("A user with this email already exists.");
        }

        // --- Income ---
        if (!Validator.isValidIncome(request.getAnnualIncome())) {
            throw new BadRequestException("Income must be a positive number.");
        }

        // --- Credit Score ---
        if (!Validator.isValidCreditScore(request.getCreditScore())) {
            throw new BadRequestException("Credit score must be between 300 and 900.");
        }

        // --- Employment ---
        if (request.getEmploymentStatus() == null ||
                (!request.getEmploymentStatus().equals("Employed") &&
                 !request.getEmploymentStatus().equals("Self-Employed") &&
                 !request.getEmploymentStatus().equals("Unemployed"))) {
            throw new BadRequestException("Employment status must be 'Employed', 'Self-Employed', or 'Unemployed'.");
        }

        // --- Years at Company ---
        if (!Validator.isValidYearsAtCompany(request.getYearsAtCompany())) {
            throw new BadRequestException("Years at company must be between 0 and 60.");
        }

        // --- Debts ---
        if (!Validator.isValidDebt(request.getExistingDebts())) {
            throw new BadRequestException("Existing debts cannot be negative.");
        }

        // --- Create & Save ---
        String userId = idGen.generateUserId();
        String registrationDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        User user = new User(
                userId,
                userId,   // username
                "123456", // password
                "CUSTOMER", // role
                request.getName().trim(),
                request.getEmail().trim(),
                request.getAnnualIncome(),
                request.getCreditScore(),
                request.getEmploymentStatus(),
                request.getCompanyName(),
                request.getJobRole(),
                request.getJobDepartment(),
                request.getYearsAtCompany(),
                request.getExistingDebts(),
                registrationDate
        );

        return userRepo.save(user);
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    @Transactional(readOnly = true)
    public User getUserById(String userId) {
        return userRepo.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }
}
