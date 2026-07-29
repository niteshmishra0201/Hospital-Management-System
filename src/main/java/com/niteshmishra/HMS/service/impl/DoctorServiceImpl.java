package com.niteshmishra.HMS.service.impl;

import com.niteshmishra.HMS.dto.DoctorRequestDto;
import com.niteshmishra.HMS.dto.DoctorResponseDto;
import com.niteshmishra.HMS.entity.Doctor;
import com.niteshmishra.HMS.exception.DuplicateResourceException;
import com.niteshmishra.HMS.exception.ResourceNotFoundException;
import com.niteshmishra.HMS.repository.DoctorRepository;
import com.niteshmishra.HMS.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;

    @Override
    @Transactional
    public DoctorResponseDto createDoctor(DoctorRequestDto requestDto) {
        if (doctorRepository.existsByEmail(requestDto.getEmail())) {
            throw new DuplicateResourceException("A doctor with this email already exists");
        }
        if (doctorRepository.existsByPhone(requestDto.getPhone())) {
            throw new DuplicateResourceException("A doctor with this phone number already exists");
        }

        Doctor doctor = mapToEntity(requestDto);
        Doctor savedDoctor = doctorRepository.save(doctor);
        return mapToResponseDto(savedDoctor);
    }

    @Override
    public DoctorResponseDto getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));
        return mapToResponseDto(doctor);
    }

    @Override
    public Page<DoctorResponseDto> getAllDoctors(Pageable pageable) {
        return doctorRepository.findAll(pageable)
                .map(this::mapToResponseDto);
    }

    @Override
    public Page<DoctorResponseDto> getDoctorsBySpecialization(String specialization, Pageable pageable) {
        return doctorRepository.findBySpecialization(specialization, pageable)
                .map(this::mapToResponseDto);
    }

    @Override
    @Transactional
    public DoctorResponseDto updateDoctor(Long id, DoctorRequestDto requestDto) {
        Doctor existingDoctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));

        existingDoctor.setFirstName(requestDto.getFirstName());
        existingDoctor.setLastName(requestDto.getLastName());
        existingDoctor.setSpecialization(requestDto.getSpecialization());
        existingDoctor.setQualification(requestDto.getQualification());
        existingDoctor.setPhone(requestDto.getPhone());
        existingDoctor.setEmail(requestDto.getEmail());
        existingDoctor.setYearsOfExperience(requestDto.getYearsOfExperience());
        existingDoctor.setConsultationFee(requestDto.getConsultationFee());

        Doctor updatedDoctor = doctorRepository.save(existingDoctor);
        return mapToResponseDto(updatedDoctor);
    }

    @Override
    @Transactional
    public void deleteDoctor(Long id) {
        if (!doctorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Doctor not found with id: " + id);
        }
        doctorRepository.deleteById(id);
    }

    private Doctor mapToEntity(DoctorRequestDto dto) {
        return Doctor.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .specialization(dto.getSpecialization())
                .qualification(dto.getQualification())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .yearsOfExperience(dto.getYearsOfExperience())
                .consultationFee(dto.getConsultationFee())
                .build();
    }

    private DoctorResponseDto mapToResponseDto(Doctor doctor) {
        return DoctorResponseDto.builder()
                .id(doctor.getId())
                .firstName(doctor.getFirstName())
                .lastName(doctor.getLastName())
                .specialization(doctor.getSpecialization())
                .qualification(doctor.getQualification())
                .phone(doctor.getPhone())
                .email(doctor.getEmail())
                .yearsOfExperience(doctor.getYearsOfExperience())
                .consultationFee(doctor.getConsultationFee())
                .createdAt(doctor.getCreatedAt())
                .updatedAt(doctor.getUpdatedAt())
                .build();
    }
}