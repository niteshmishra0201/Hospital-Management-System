package com.niteshmishra.HMS.service;

import com.niteshmishra.HMS.dto.MedicalRecordRequestDto;
import com.niteshmishra.HMS.dto.MedicalRecordResponseDto;
import com.niteshmishra.HMS.dto.PatientRequestDto;
import com.niteshmishra.HMS.dto.PatientResponseDto;


import java.util.List;

public interface PatientService {
    PatientResponseDto createPatient(PatientRequestDto requestDto);
    PatientResponseDto getPatientById(Long id);
    List<PatientResponseDto> getAllPatients();
    PatientResponseDto updatePatient(Long id, PatientRequestDto requestDto);
    void deletePatient(Long id);
    MedicalRecordResponseDto addMedicalRecord(Long patientId, MedicalRecordRequestDto requestDto);
    List<MedicalRecordResponseDto> getMedicalRecords(Long patientId);
}