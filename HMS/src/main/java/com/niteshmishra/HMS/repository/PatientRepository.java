package com.niteshmishra.HMS.repository;

import com.niteshmishra.HMS.entity.Patient;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    boolean existsByEmail(@NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email);

    boolean existsByPhone(@NotBlank(message = "Phone number is required") @Pattern(regexp = "\\d{10}", message = "Phone number must be exactly 10 digits") String phone);
}