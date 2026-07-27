package com.niteshmishra.HMS.service.impl;

import com.niteshmishra.HMS.dto.MedicalRecordRequestDto;
import com.niteshmishra.HMS.dto.MedicalRecordResponseDto;
import com.niteshmishra.HMS.dto.PatientRequestDto;
import com.niteshmishra.HMS.dto.PatientResponseDto;
import com.niteshmishra.HMS.entity.MedicalRecord;
import com.niteshmishra.HMS.entity.Patient;
import com.niteshmishra.HMS.exception.DuplicateResourceException;
import com.niteshmishra.HMS.exception.ResourceNotFoundException;
import com.niteshmishra.HMS.repository.MedicalRecordRepository;
import com.niteshmishra.HMS.repository.PatientRepository;
import com.niteshmishra.HMS.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    @Override
    @Transactional
    public PatientResponseDto createPatient(PatientRequestDto requestDto) {
        if (patientRepository.existsByEmail(requestDto.getEmail())) {
            throw new DuplicateResourceException("A patient with this email already exists");
        }
        if (patientRepository.existsByPhone(requestDto.getPhone())) {
            throw new DuplicateResourceException("A patient with this phone number already exists");
        }

        Patient patient = mapToEntity(requestDto);
        Patient savedPatient = patientRepository.save(patient);
        return mapToResponseDto(savedPatient);
    }

    @Override
    public PatientResponseDto getPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));
        return mapToResponseDto(patient);
    }

    @Override
    public List<PatientResponseDto> getAllPatients() {
        return patientRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public PatientResponseDto updatePatient(Long id, PatientRequestDto requestDto) {
        Patient existingPatient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));

        existingPatient.setFirstName(requestDto.getFirstName());
        existingPatient.setLastName(requestDto.getLastName());
        existingPatient.setDateOfBirth(requestDto.getDateOfBirth());
        existingPatient.setGender(requestDto.getGender());
        existingPatient.setPhone(requestDto.getPhone());
        existingPatient.setEmail(requestDto.getEmail());
        existingPatient.setAddress(requestDto.getAddress());
        existingPatient.setBloodGroup(requestDto.getBloodGroup());

        Patient updatedPatient = patientRepository.save(existingPatient);
        return mapToResponseDto(updatedPatient);
    }

    @Override
    @Transactional
    public void deletePatient(Long id) {
        if (!patientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Patient not found with id: " + id);
        }
        patientRepository.deleteById(id);
    }

    @Override
    @Transactional
    public MedicalRecordResponseDto addMedicalRecord(Long patientId, MedicalRecordRequestDto requestDto) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));

        MedicalRecord record = MedicalRecord.builder()
                .patient(patient)
                .diagnosis(requestDto.getDiagnosis())
                .treatmentPlan(requestDto.getTreatmentPlan())
                .notes(requestDto.getNotes())
                .recordDate(requestDto.getRecordDate())
                .build();

        MedicalRecord saved = medicalRecordRepository.save(record);
        return mapToRecordResponseDto(saved);
    }

    @Override
    public List<MedicalRecordResponseDto> getMedicalRecords(Long patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found with id: " + patientId);
        }
        return medicalRecordRepository.findByPatientId(patientId)
                .stream()
                .map(this::mapToRecordResponseDto)
                .toList();
    }

    private MedicalRecordResponseDto mapToRecordResponseDto(MedicalRecord record) {
        return MedicalRecordResponseDto.builder()
                .id(record.getId())
                .diagnosis(record.getDiagnosis())
                .treatmentPlan(record.getTreatmentPlan())
                .notes(record.getNotes())
                .recordDate(record.getRecordDate())
                .createdAt(record.getCreatedAt())
                .build();
    }

    private Patient mapToEntity(PatientRequestDto dto) {
        return Patient.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .dateOfBirth(dto.getDateOfBirth())
                .gender(dto.getGender())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .address(dto.getAddress())
                .bloodGroup(dto.getBloodGroup())
                .build();
    }

    private PatientResponseDto mapToResponseDto(Patient patient) {
        return PatientResponseDto.builder()
                .id(patient.getId())
                .firstName(patient.getFirstName())
                .lastName(patient.getLastName())
                .dateOfBirth(patient.getDateOfBirth())
                .gender(patient.getGender())
                .phone(patient.getPhone())
                .email(patient.getEmail())
                .address(patient.getAddress())
                .bloodGroup(patient.getBloodGroup())
                .createdAt(patient.getCreatedAt())
                .updatedAt(patient.getUpdatedAt())
                .build();
    }
}