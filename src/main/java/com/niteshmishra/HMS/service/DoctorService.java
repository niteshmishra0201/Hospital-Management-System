package com.niteshmishra.HMS.service;

import com.niteshmishra.HMS.dto.DoctorRequestDto;
import com.niteshmishra.HMS.dto.DoctorResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DoctorService {
    DoctorResponseDto createDoctor(DoctorRequestDto requestDto);
    DoctorResponseDto getDoctorById(Long id);
    Page<DoctorResponseDto> getAllDoctors(Pageable pageable);
    Page<DoctorResponseDto> getDoctorsBySpecialization(String specialization, Pageable pageable);
    DoctorResponseDto updateDoctor(Long id, DoctorRequestDto requestDto);
    void deleteDoctor(Long id);
}