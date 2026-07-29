package com.niteshmishra.HMS.service.impl;

import com.niteshmishra.HMS.dto.AppointmentRequestDto;
import com.niteshmishra.HMS.dto.AppointmentResponseDto;
import com.niteshmishra.HMS.entity.Appointment;
import com.niteshmishra.HMS.entity.AppointmentStatus;
import com.niteshmishra.HMS.entity.Doctor;
import com.niteshmishra.HMS.entity.Patient;
import com.niteshmishra.HMS.exception.ConflictException;
import com.niteshmishra.HMS.exception.ResourceNotFoundException;
import com.niteshmishra.HMS.repository.AppointmentRepository;
import com.niteshmishra.HMS.repository.DoctorRepository;
import com.niteshmishra.HMS.repository.PatientRepository;
import com.niteshmishra.HMS.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.niteshmishra.HMS.event.AppointmentBookedEvent;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final ApplicationEventPublisher eventPublisher;

    private static final long BUFFER_MINUTES = 30;

    @Override
    @Transactional
    public AppointmentResponseDto createAppointment(AppointmentRequestDto requestDto) {

        Patient patient = patientRepository.findById(requestDto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with id: " + requestDto.getPatientId()));

        Doctor doctor = doctorRepository.findById(requestDto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor not found with id: " + requestDto.getDoctorId()));

        checkDoctorAvailability(doctor.getId(), requestDto.getAppointmentDateTime(), null);

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentDateTime(requestDto.getAppointmentDateTime())
                .reasonForVisit(requestDto.getReasonForVisit())
                .status(AppointmentStatus.SCHEDULED)
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        eventPublisher.publishEvent(new AppointmentBookedEvent(this, saved, false));
        return mapToResponseDto(saved);
    }

    @Override
    public AppointmentResponseDto getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
        return mapToResponseDto(appointment);
    }


    @Override
    public List<AppointmentResponseDto> getAllAppointments() {
        return appointmentRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    public List<AppointmentResponseDto> getAppointmentsByDoctor(Long doctorId, AppointmentStatus status) {
        List<Appointment> appointments = (status != null)
                ? appointmentRepository.findByDoctorIdAndStatus(doctorId, status)
                : appointmentRepository.findByDoctorId(doctorId);

        return appointments.stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    public List<AppointmentResponseDto> getAppointmentsByPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId)
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public AppointmentResponseDto rescheduleAppointment(Long id, AppointmentRequestDto requestDto) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        // Re-check availability for the new time, excluding this appointment itself
        checkDoctorAvailability(appointment.getDoctor().getId(), requestDto.getAppointmentDateTime(), id);

        appointment.setAppointmentDateTime(requestDto.getAppointmentDateTime());
        appointment.setReasonForVisit(requestDto.getReasonForVisit());
        appointment.setStatus(AppointmentStatus.RESCHEDULED);

        Appointment updated = appointmentRepository.save(appointment);
        eventPublisher.publishEvent(new AppointmentBookedEvent(this, updated, true));
        return mapToResponseDto(updated);
    }

    @Override
    @Transactional
    public AppointmentResponseDto cancelAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        appointment.setStatus(AppointmentStatus.CANCELLED);
        Appointment updated = appointmentRepository.save(appointment);
        return mapToResponseDto(updated);
    }

    @Override
    @Transactional
    public AppointmentResponseDto completeAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        appointment.setStatus(AppointmentStatus.COMPLETED);
        Appointment updated = appointmentRepository.save(appointment);
        return mapToResponseDto(updated);
    }

    // --- The core business rule, extracted into its own method ---

    private void checkDoctorAvailability(Long doctorId, LocalDateTime requestedTime, Long excludeAppointmentId) {
        LocalDateTime windowStart = requestedTime.minusMinutes(BUFFER_MINUTES);
        LocalDateTime windowEnd = requestedTime.plusMinutes(BUFFER_MINUTES);

        List<Appointment> conflicts = appointmentRepository
                .findConflictingAppointments(doctorId, windowStart, windowEnd);

        boolean hasRealConflict = conflicts.stream()
                .anyMatch(a -> !a.getId().equals(excludeAppointmentId));

        if (hasRealConflict) {
            throw new ConflictException(
                    "Doctor is already booked within 30 minutes of the requested time");
        }
    }

    private AppointmentResponseDto mapToResponseDto(Appointment appointment) {
        return AppointmentResponseDto.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatient().getId())
                .patientName(appointment.getPatient().getFirstName() + " " + appointment.getPatient().getLastName())
                .doctorId(appointment.getDoctor().getId())
                .doctorName(appointment.getDoctor().getFirstName() + " " + appointment.getDoctor().getLastName())
                .appointmentDateTime(appointment.getAppointmentDateTime())
                .status(appointment.getStatus())
                .reasonForVisit(appointment.getReasonForVisit())
                .createdAt(appointment.getCreatedAt())
                .updatedAt(appointment.getUpdatedAt())
                .build();
    }
}