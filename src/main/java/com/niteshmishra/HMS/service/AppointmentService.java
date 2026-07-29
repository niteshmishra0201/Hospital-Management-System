package com.niteshmishra.HMS.service;

import com.niteshmishra.HMS.dto.AppointmentRequestDto;
import com.niteshmishra.HMS.dto.AppointmentResponseDto;
import com.niteshmishra.HMS.entity.AppointmentStatus;

import java.util.List;

public interface AppointmentService {
    AppointmentResponseDto createAppointment(AppointmentRequestDto requestDto);
    AppointmentResponseDto getAppointmentById(Long id);
    List<AppointmentResponseDto> getAllAppointments();
    List<AppointmentResponseDto> getAppointmentsByDoctor(Long doctorId, AppointmentStatus status);
    List<AppointmentResponseDto> getAppointmentsByPatient(Long patientId);
    AppointmentResponseDto rescheduleAppointment(Long id, AppointmentRequestDto requestDto);
    AppointmentResponseDto cancelAppointment(Long id);
    AppointmentResponseDto completeAppointment(Long id);
}