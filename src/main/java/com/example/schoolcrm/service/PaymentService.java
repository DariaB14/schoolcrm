package com.example.schoolcrm.service;

import com.example.schoolcrm.dto.readDTO.PaymentReadTo;
import com.example.schoolcrm.dto.updateDTO.PaymentUpdateTo;
import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Payment;
import com.example.schoolcrm.entity.Student;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.enums.PaymentStatus;
import com.example.schoolcrm.exception.AccessDeniedException;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.repositories.GroupRepository;
import com.example.schoolcrm.repositories.PaymentRepository;
import com.example.schoolcrm.repositories.StudentRepository;
import com.example.schoolcrm.repositories.TeacherRepository;
import lombok.RequiredArgsConstructor;
import com.example.schoolcrm.mapper.PaymentMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final StudentRepository studentRepository;
    private final GroupRepository groupRepository;
    private final PaymentMapper paymentMapper;

    @Transactional(readOnly = true)
    public Page<PaymentReadTo> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Payment> payments;
        payments = paymentRepository.findAll(pageable);
        return payments.map(paymentMapper::toDto);
    }

    @Transactional(readOnly = true)
    public PaymentReadTo findById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + id));
        return paymentMapper.toDto(payment);
    }

    public PaymentReadTo create(PaymentUpdateTo paymentTo) {
        Payment payment = paymentMapper.toEntity(paymentTo);

        Student student = studentRepository.findById(paymentTo.getStudentId())
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + paymentTo.getStudentId()));
        payment.setStudent(student);

        if (paymentTo.getGroupId() != null) {
            Group group = groupRepository.findById(paymentTo.getGroupId())
                    .orElseThrow(() -> new EntityNotFoundException("Group not found with id: " + paymentTo.getGroupId()));
            payment.setGroup(group);
        }

        if (payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDateTime.now());
        }

        Payment saved = paymentRepository.save(payment);
        return paymentMapper.toDto(saved);
    }

    public PaymentReadTo update(Long id, PaymentUpdateTo paymentTo) {
        Payment existing = paymentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + id));

        paymentMapper.updateEntityFromDto(paymentTo, existing);

        if (!paymentTo.getStudentId().equals(existing.getStudent().getId())) {
            Student student = studentRepository.findById(paymentTo.getStudentId())
                    .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + paymentTo.getStudentId()));
            existing.setStudent(student);
        }

        if (paymentTo.getGroupId() != null &&
                (existing.getGroup() == null || !paymentTo.getGroupId().equals(existing.getGroup().getId()))) {
            Group group = groupRepository.findById(paymentTo.getGroupId())
                    .orElseThrow(() -> new EntityNotFoundException("Group not found with id: " + paymentTo.getGroupId()));
            existing.setGroup(group);
        }

        Payment updated = paymentRepository.save(existing);
        return paymentMapper.toDto(updated);
    }

    public PaymentReadTo updateStatus(Long id, PaymentStatus status) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + id));

        payment.setStatus(status);
        if (status == PaymentStatus.COMPLETED && payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDateTime.now());
        }

        Payment updated = paymentRepository.save(payment);
        return paymentMapper.toDto(updated);
    }

    @Transactional(readOnly = true)
    public List<PaymentReadTo> findByStudentId(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));

        return paymentMapper.toDtoList(paymentRepository.findByStudent(student));
    }

    @Transactional(readOnly = true)
    public List<PaymentReadTo> findByPeriod(String period) {
        return paymentMapper.toDtoList(paymentRepository.findByPeriod(period));
    }

    @Transactional(readOnly = true)
    public BigDecimal getRevenueForPeriod(String period) {
        return paymentRepository.getTotalRevenueForPeriod(period);
    }
}
