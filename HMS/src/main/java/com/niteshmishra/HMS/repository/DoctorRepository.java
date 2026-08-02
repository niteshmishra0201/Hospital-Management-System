package com.niteshmishra.HMS.repository;

import com.niteshmishra.HMS.entity.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);

    Page<Doctor> findBySpecialization(String specialization, Pageable pageable);

    Page<Doctor> findAll(Pageable pageable);
}