package com.niteshmishra.HMS.service;

import com.niteshmishra.HMS.dto.BillRequestDto;
import com.niteshmishra.HMS.dto.BillResponseDto;
import com.niteshmishra.HMS.dto.PaymentRequestDto;

import java.util.List;

public interface BillService {
    BillResponseDto createBill(BillRequestDto requestDto);
    BillResponseDto getBillById(Long id);
    List<BillResponseDto> getAllBills();
    List<BillResponseDto> getBillsByPatient(Long patientId);
    BillResponseDto markAsPaid(Long id, PaymentRequestDto requestDto);
}