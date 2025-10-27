package com.example.schoolcrm.controller;

import com.example.schoolcrm.dto.readDTO.PaymentReadTo;
import com.example.schoolcrm.dto.updateDTO.PaymentUpdateTo;
import com.example.schoolcrm.enums.PaymentStatus;
import com.example.schoolcrm.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;


@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Управление платежами")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Operation(summary = "получить все платежи")
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Page<PaymentReadTo>> getAllPayments(@RequestParam(defaultValue = "0") int page,
                                                              @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(paymentService.findAll(page, size));
    }

    @Operation(summary = "получить платеж по id")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<PaymentReadTo> getPayment(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.findById(id));
    }

    @Operation(summary = "получить платеж по студенту")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<PaymentReadTo>> getPaymentsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(paymentService.findByStudentId(studentId));
    }

    @Operation(summary = "получить платеж в периоде")
    @GetMapping("/period/{period}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<PaymentReadTo>> getPaymentsByPeriod(@PathVariable String period) {
        return ResponseEntity.ok(paymentService.findByPeriod(period));
    }

    @Operation(summary = "получить сумму в периоде")
    @GetMapping("/revenue/{period}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<BigDecimal> getRevenueForPeriod(@PathVariable String period) {
        return ResponseEntity.ok(paymentService.getRevenueForPeriod(period));
    }

    @Operation(summary = "создать платеж")
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<PaymentReadTo> createPayment(@Valid @RequestBody PaymentUpdateTo paymentTo) {
        PaymentReadTo created = paymentService.create(paymentTo);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "обновить платеж")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<PaymentReadTo> updatePayment(@PathVariable Long id,
                                                       @Valid @RequestBody PaymentUpdateTo paymentTo) {
        return ResponseEntity.ok(paymentService.update(id, paymentTo));
    }

    @Operation(summary = "обновить статут платежа")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<PaymentReadTo> updatePaymentStatus(@PathVariable Long id,
                                                             @RequestParam PaymentStatus status) {
        return ResponseEntity.ok(paymentService.updateStatus(id, status));
    }
}
