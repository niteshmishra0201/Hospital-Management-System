package com.niteshmishra.HMS.controller;

import com.niteshmishra.HMS.dto.BillRequestDto;
import com.niteshmishra.HMS.dto.BillResponseDto;
import com.niteshmishra.HMS.dto.PaymentRequestDto;
import com.niteshmishra.HMS.service.BillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bill")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    @PostMapping
    public ResponseEntity<BillResponseDto> createBill(
            @Valid @RequestBody BillRequestDto requestDto) {
        BillResponseDto created = billService.createBill(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<BillResponseDto>> getAllBills(
            @RequestParam(required = false) Long patientId) {

        List<BillResponseDto> bills = (patientId != null)
                ? billService.getBillsByPatient(patientId)
                : billService.getAllBills();

        return ResponseEntity.ok(bills);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BillResponseDto> getBillById(@PathVariable Long id) {
        BillResponseDto bill = billService.getBillById(id);
        return ResponseEntity.ok(bill);
    }

    @PatchMapping("/{id}/pay")
    public ResponseEntity<BillResponseDto> markAsPaid(
            @PathVariable Long id,
            @Valid @RequestBody PaymentRequestDto requestDto) {
        BillResponseDto paid = billService.markAsPaid(id, requestDto);
        return ResponseEntity.ok(paid);
    }
}