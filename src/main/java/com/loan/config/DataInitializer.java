package com.loan.config;

import com.loan.model.User;
import com.loan.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepo) {
        return args -> {
            String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            // --- Seed Admin ---
            if (userRepo.findByUserId("admin").isEmpty()) {
                User admin = new User("admin", "admin", "admin123", "ADMIN", "System Admin", "admin@loan.com", 
                    100000, 850, "Employed", "Loan Management", "Administrator", "IT", 5, 0, date);
                userRepo.save(admin);
            }

            // 2. Seed Staff for different departments
            String[] depts = {"Home", "Car", "Personal", "Education", "Business", "General"};
            for (String dept : depts) {
                String id = "staff_" + dept.toLowerCase();
                if (userRepo.findByUserId(id).isEmpty()) {
                    User staff = new User(id, id, "staff123", "STAFF", dept + " Staff", 
                        id + "@loan.com", 60000, 750, "Employed", "Loan Management", "Loan Officer", dept, 3, 0, date);
                    userRepo.save(staff);
                }
            }

            // 3. Seed a Customer for testing
            if (userRepo.findByUserId("USR00001").isEmpty()) {
                User customer = new User("USR00001", "USR00001", "123456", "CUSTOMER", "Test Customer", 
                    "customer@example.com", 50000, 720, "Employed", "Acme Corp", "Customer", "Sales", 2, 0, date);
                userRepo.save(customer);
            }
        };
    }
}
