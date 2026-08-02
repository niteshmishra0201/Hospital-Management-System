package com.niteshmishra.HMS.service.impl;

import com.niteshmishra.HMS.dto.BillRequestDto;
import com.niteshmishra.HMS.dto.BillResponseDto;
import com.niteshmishra.HMS.dto.PaymentRequestDto;
import com.niteshmishra.HMS.entity.*;
import com.niteshmishra.HMS.exception.ConflictException;
import com.niteshmishra.HMS.exception.ResourceNotFoundException;
import com.niteshmishra.HMS.repository.AppointmentRepository;
import com.niteshmishra.HMS.repository.BillRepository;
import com.niteshmishra.HMS.service.BillService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BillServiceImpl implements BillService {

    private final BillRepository billRepository;
    private final AppointmentRepository appointmentRepository;

    @Override
    @Transactional
    public BillResponseDto createBill(BillRequestDto requestDto) {

        Appointment appointment = appointmentRepository.findById(requestDto.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Appointment not found with id: " + requestDto.getAppointmentId()));

        // Rule 1: appointment must be COMPLETED before it can be billed
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new ConflictException(
                    "Cannot create a bill for an appointment that is not COMPLETED (current status: "
                            + appointment.getStatus() + ")");
        }

        // Rule 2: no duplicate bill for the same appointment
        if (billRepository.existsByAppointmentId(appointment.getId())) {
            throw new ConflictException(
                    "A bill already exists for appointment id: " + appointment.getId());
        }

        // Rule 3: amount is derived from the doctor's consultation fee — never client-supplied
        Double amount = appointment.getDoctor().getConsultationFee();

        Bill bill = Bill.builder()
                .appointment(appointment)
                .patient(appointment.getPatient())
                .amount(amount)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        Bill saved = billRepository.save(bill);
        return mapToResponseDto(saved);
    }

    @Override
    public BillResponseDto getBillById(Long id) {
        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found with id: " + id));
        return mapToResponseDto(bill);
    }

    @Override
    public List<BillResponseDto> getAllBills() {
        return billRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    public List<BillResponseDto> getBillsByPatient(Long patientId) {
        return billRepository.findByPatientId(patientId)
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public BillResponseDto markAsPaid(Long id, PaymentRequestDto requestDto) {
        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found with id: " + id));

        bill.setPaymentStatus(PaymentStatus.PAID);
        bill.setPaymentMethod(requestDto.getPaymentMethod());
        bill.setPaidDate(LocalDateTime.now());

        Bill updated = billRepository.save(bill);
        return mapToResponseDto(updated);
    }

    private BillResponseDto mapToResponseDto(Bill bill) {
        return BillResponseDto.builder()
                .id(bill.getId())
                .appointmentId(bill.getAppointment().getId())
                .patientId(bill.getPatient().getId())
                .patientName(bill.getPatient().getFirstName() + " " + bill.getPatient().getLastName())
                .amount(bill.getAmount())
                .paymentStatus(bill.getPaymentStatus())
                .paymentMethod(bill.getPaymentMethod())
                .issuedDate(bill.getIssuedDate())
                .paidDate(bill.getPaidDate())
                .build();
    }
}