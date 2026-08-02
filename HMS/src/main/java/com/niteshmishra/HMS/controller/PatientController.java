package com.niteshmishra.HMS.controller;

import com.niteshmishra.HMS.dto.PatientRequestDto;
import com.niteshmishra.HMS.dto.PatientResponseDto;
import com.niteshmishra.HMS.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.niteshmishra.HMS.dto.MedicalRecordRequestDto;
import com.niteshmishra.HMS.dto.MedicalRecordResponseDto;

import java.util.List;

@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @PostMapping
    public ResponseEntity<PatientResponseDto> createPatient(
            @Valid @RequestBody PatientRequestDto requestDto) {
        PatientResponseDto created = patientService.createPatient(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<PatientResponseDto>> getAllPatients() {
        List<PatientResponseDto> patients = patientService.getAllPatients();
        return ResponseEntity.ok(patients);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientResponseDto> getPatientById(@PathVariable Long id) {
        PatientResponseDto patient = patientService.getPatientById(id);
        return ResponseEntity.ok(patient);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PatientResponseDto> updatePatient(
            @PathVariable Long id,
            @Valid @RequestBody PatientRequestDto requestDto) {
        PatientResponseDto updated = patientService.updatePatient(id, requestDto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/records")
    public ResponseEntity<MedicalRecordResponseDto> addMedicalRecord(
            @PathVariable Long id,
            @Valid @RequestBody MedicalRecordRequestDto requestDto) {
        MedicalRecordResponseDto created = patientService.addMedicalRecord(id, requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}/records")
    public ResponseEntity<List<MedicalRecordResponseDto>> getMedicalRecords(@PathVariable Long id) {
        List<MedicalRecordResponseDto> records = patientService.getMedicalRecords(id);
        return ResponseEntity.ok(records);
    }
}