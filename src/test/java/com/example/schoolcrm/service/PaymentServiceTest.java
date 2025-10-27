package com.example.schoolcrm.service;

import com.example.schoolcrm.dto.readDTO.PaymentReadTo;
import com.example.schoolcrm.dto.updateDTO.PaymentUpdateTo;
import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Payment;
import com.example.schoolcrm.entity.Student;
import com.example.schoolcrm.enums.Language;
import com.example.schoolcrm.enums.PaymentStatus;
import com.example.schoolcrm.enums.PaymentType;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.mapper.PaymentMapper;
import com.example.schoolcrm.repositories.GroupRepository;
import com.example.schoolcrm.repositories.PaymentRepository;
import com.example.schoolcrm.repositories.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {
    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private PaymentMapper paymentMapper;

    @InjectMocks
    private PaymentService paymentService;

    private Student student;
    private Group group;
    private Payment payment;
    private PaymentReadTo paymentReadTo;
    private PaymentUpdateTo paymentUpdateTo;

    @BeforeEach
    void setUp() {
        student = Student.builder()
                .id(1L)
                .firstName("Alice")
                .lastName("Baker")
                .build();

        group = Group.builder()
                .id(1L)
                .name("English for fun")
                .language(Language.ENGLISH)
                .build();

        payment = Payment.builder()
                .id(1L)
                .amount(new BigDecimal("100.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .description("Test payment")
                .student(student)
                .group(group)
                .period("2025-01")
                .build();

        paymentReadTo = PaymentReadTo.builder()
                .amount(new BigDecimal("100.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .description("Test payment")
                .studentId(1L)
                .groupId(1L)
                .period("2025-01")
                .build();
        paymentReadTo.setId(1L);


        paymentUpdateTo = PaymentUpdateTo.builder()
                .amount(new BigDecimal("100.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .description("Test payment")
                .studentId(1L)
                .groupId(1L)
                .period("2025-01")
                .build();
    }

    @Test
    void findAll(){
        Pageable pageable = PageRequest.of(0, 10);
        Page<Payment> paymentPage = new PageImpl<>(List.of(payment));

        when(paymentRepository.findAll(pageable)).thenReturn(paymentPage);
        when(paymentMapper.toDto(payment)).thenReturn(paymentReadTo);

        Page<PaymentReadTo> result=paymentService.findAll(0, 10);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(paymentReadTo);

        verify(paymentRepository).findAll(pageable);
        verify(paymentMapper).toDto(payment);
    }

    @Test
    void findById(){
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(paymentMapper.toDto(payment)).thenReturn(paymentReadTo);

        PaymentReadTo result=paymentService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(paymentReadTo);

        verify(paymentRepository).findById(1L);
        verify(paymentMapper).toDto(payment);
    }

    @Test
    void findByIdWhenNotFound(){
        when(paymentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.findById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                        .hasMessage("Payment not found with id: 1");

        verify(paymentRepository).findById(1L);
    }

    @Test
    void create(){
        when(paymentMapper.toEntity(paymentUpdateTo)).thenReturn(payment);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(paymentRepository.save(payment)).thenReturn(payment);
        when(paymentMapper.toDto(payment)).thenReturn(paymentReadTo);

        PaymentReadTo result=paymentService.create(paymentUpdateTo);

        assertThat(result).isNotNull();

        verify(paymentMapper).toEntity(paymentUpdateTo);
        verify(studentRepository).findById(1L);
        verify(groupRepository).findById(1L);
        verify(paymentRepository).save(payment);
        verify(paymentMapper).toDto(payment);
    }

    @Test
    void createWhenStudentNotFound(){
        when(paymentMapper.toEntity(paymentUpdateTo)).thenReturn(payment);
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.create(paymentUpdateTo))
                .isInstanceOf(EntityNotFoundException.class)
                        .hasMessage("Student not found with id: 1");

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void createWhenGroupNotFound(){
        when(paymentMapper.toEntity(paymentUpdateTo)).thenReturn(payment);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.create(paymentUpdateTo))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Group not found with id: 1");

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void update(){
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);
        when(paymentMapper.toDto(payment)).thenReturn(paymentReadTo);

        PaymentReadTo result = paymentService.update(1L, paymentUpdateTo);

        assertThat(result).isNotNull();

        verify(paymentRepository).findById(1L);
        verify(paymentMapper).updateEntityFromDto(paymentUpdateTo, payment);
        verify(studentRepository, never()).findById(any());
        verify(groupRepository, never()).findById(any());
        verify(paymentRepository).save(payment);
    }

    @Test
    void updateWhenPaymentNotFound(){
        when(paymentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.update(1L, paymentUpdateTo))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Payment not found with id: 1");

        verify(paymentRepository).findById(1L);
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void updateWhenStudentNotFound(){
        PaymentUpdateTo newUpdateTos = PaymentUpdateTo.builder()
                .amount(new BigDecimal("100.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .description("Test payment")
                .studentId(999L)
                .groupId(1L)
                .period("2025-01")
                .build();

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.update(1L, newUpdateTos))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Student not found with id: 999");

        verify(paymentRepository).findById(1L);
        verify(studentRepository).findById(999L);
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void updateWhenGroupNotFound(){
        PaymentUpdateTo newUpdateTos = PaymentUpdateTo.builder()
                .amount(new BigDecimal("100.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .description("Test payment")
                .studentId(1L)
                .groupId(999L)
                .period("2025-01")
                .build();

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(groupRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.update(1L, newUpdateTos))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Group not found with id: 999");

        verify(paymentRepository).findById(1L);
        verify(studentRepository, never()).findById(any());
        verify(groupRepository).findById(999L);
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void updateStatus(){
        PaymentStatus newStatus = PaymentStatus.COMPLETED;
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(payment);
        when(paymentMapper.toDto(payment)).thenReturn(paymentReadTo);

        PaymentReadTo result=paymentService.updateStatus(1L, newStatus);

        assertThat(result).isNotNull();
        assertThat(payment.getStatus()).isEqualTo(newStatus);
        verify(paymentRepository).findById(1L);
        verify(paymentRepository).save(payment);
        verify(paymentMapper).toDto(payment);
    }

    @Test
    void updateStatusWhenPaymentNotFound(){
        PaymentStatus newStatus = PaymentStatus.COMPLETED;
        when(paymentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.updateStatus(1L, newStatus))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Payment not found with id: 1");

        verify(paymentRepository).findById(1L);
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void findByStudentId(){
        List<Payment> payments = List.of(payment);
        List<PaymentReadTo> paymentReadTos = List.of(paymentReadTo);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(paymentRepository.findByStudent(student)).thenReturn(payments);
        when(paymentMapper.toDtoList(payments)).thenReturn(paymentReadTos);

        List<PaymentReadTo> result=paymentService.findByStudentId(1L);

        assertThat(result).hasSize(1);

        verify(paymentRepository).findByStudent(student);
    }

    @Test
    void findByStudentIdWhenStudentNotFound(){
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.findByStudentId(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Student not found with id: 1");
    }

    @Test
    void findByPeriod(){
        when(paymentRepository.findByPeriod("2025-01")).thenReturn(List.of(payment));
        when(paymentMapper.toDtoList(List.of(payment))).thenReturn(List.of(paymentReadTo));

        List<PaymentReadTo> result = paymentService.findByPeriod("2025-01");

        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);

        verify(paymentRepository).findByPeriod("2025-01");
        verify(paymentMapper).toDtoList(List.of(payment));
    }

    @Test
    void getRevenueForPeriod(){
        BigDecimal expectedRevenue = new BigDecimal("1000.00");
        when(paymentRepository.getTotalRevenueForPeriod("2025-01")).thenReturn(expectedRevenue);

        BigDecimal result = paymentService.getRevenueForPeriod("2025-01");

        assertThat(result).isEqualTo(expectedRevenue);
        verify(paymentRepository).getTotalRevenueForPeriod("2025-01");
    }

}
