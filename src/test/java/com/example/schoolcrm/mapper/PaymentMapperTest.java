package com.example.schoolcrm.mapper;

import com.example.schoolcrm.config.MappingEnrichmentService;
import com.example.schoolcrm.dto.readDTO.PaymentReadTo;
import com.example.schoolcrm.dto.updateDTO.PaymentUpdateTo;
import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Payment;
import com.example.schoolcrm.entity.Student;
import com.example.schoolcrm.enums.PaymentStatus;
import com.example.schoolcrm.enums.PaymentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PaymentMapperTest {
    @Mock
    private MappingEnrichmentService enrichmentService;

    private PaymentMapper paymentMapper;

    @BeforeEach
    void setUp() {
        paymentMapper = new PaymentMapper() {
            @Override
            public PaymentReadTo toDto(Payment entity) {
                if (entity == null) {
                    return null;
                }

                PaymentReadTo dto = PaymentReadTo.builder()
                        .amount(entity.getAmount())
                        .paymentDate(entity.getPaymentDate())
                        .paymentType(entity.getPaymentType())
                        .status(entity.getStatus())
                        .description(entity.getDescription())
                        .studentId(entity.getStudent() != null ? entity.getStudent().getId() : null)
                        .groupId(entity.getGroup() != null ? entity.getGroup().getId() : null)
                        .period(entity.getPeriod())
                        .studentName(null)
                        .groupName(null)
                        .build();
                dto.setId(entity.getId());

                enrichmentService.enrichPaymentDto(entity, dto);
                return dto;
            }

            @Override
            public List<PaymentReadTo> toDtoList(List<Payment> entities) {
                if (entities == null) {
                    return List.of();
                }
                return entities.stream()
                        .map(this::toDto)
                        .collect(Collectors.toList());
            }

            @Override
            public Payment toEntity(PaymentUpdateTo dto) {
                if (dto == null) {
                    return null;
                }

                return Payment.builder()
                        .id(null)
                        .amount(dto.getAmount())
                        .paymentDate(dto.getPaymentDate())
                        .paymentType(dto.getPaymentType())
                        .status(dto.getStatus())
                        .description(dto.getDescription())
                        .period(dto.getPeriod())
                        .student(null)
                        .group(null)
                        .build();
            }

            @Override
            public void updateEntityFromDto(PaymentUpdateTo dto, Payment entity) {
                if (dto == null || entity == null) {
                    return;
                }
                if (dto.getAmount() != null) {
                    entity.setAmount(dto.getAmount());
                }
                if (dto.getPaymentDate() != null) {
                    entity.setPaymentDate(dto.getPaymentDate());
                }
                if (dto.getPaymentType() != null) {
                    entity.setPaymentType(dto.getPaymentType());
                }
                if (dto.getStatus() != null) {
                    entity.setStatus(dto.getStatus());
                }
                if (dto.getDescription() != null) {
                    entity.setDescription(dto.getDescription());
                }
                if (dto.getPeriod() != null) {
                    entity.setPeriod(dto.getPeriod());
                }
            }
        };
    }

    @Test
    void toDto() {

        Payment payment = Payment.builder()
                .id(1L)
                .amount(new BigDecimal("100.50"))
                .paymentDate(LocalDateTime.of(2024, 1, 15, 14, 30))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.COMPLETED)
                .description("for january")
                .student(Student.builder().id(10L).build())
                .group(Group.builder().id(20L).build())
                .period("2024-01")
                .build();

        PaymentReadTo result = paymentMapper.toDto(payment);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getAmount()).isEqualTo(new BigDecimal("100.50"));
        assertThat(result.getPaymentDate()).isEqualTo(LocalDateTime.of(2024, 1, 15, 14, 30));
        assertThat(result.getPaymentType()).isEqualTo(PaymentType.CARD);
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.COMPLETED);
        assertThat(result.getDescription()).isEqualTo("for january");
        assertThat(result.getStudentId()).isEqualTo(10L);
        assertThat(result.getGroupId()).isEqualTo(20L);
        assertThat(result.getPeriod()).isEqualTo("2024-01");
        assertThat(result.getPaymentTypeDisplayName()).isEqualTo(PaymentType.CARD.getDisplayName());
        assertThat(result.getStatusDisplayName()).isEqualTo(PaymentStatus.COMPLETED.getDisplayName());

        assertThat(result.getStudentName()).isNull();
        assertThat(result.getGroupName()).isNull();
    }

    @Test
    void toDtoWithNullRelations() {
        Payment payment = Payment.builder()
                .id(1L)
                .amount(new BigDecimal("50.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .period("2024-02")
                .student(null)
                .group(null)
                .paymentDate(null)
                .description(null)
                .build();

        PaymentReadTo result = paymentMapper.toDto(payment);

        assertThat(result).isNotNull();
        assertThat(result.getStudentId()).isNull();
        assertThat(result.getGroupId()).isNull();
        assertThat(result.getPaymentDate()).isNull();
        assertThat(result.getDescription()).isNull();
        assertThat(result.getPaymentTypeDisplayName()).isEqualTo(PaymentType.CARD.getDisplayName());
    }

    @Test
    void toDtoWithCallEnrichmentService() {
        Payment payment = Payment.builder()
                .id(1L)
                .amount(new BigDecimal("100.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.COMPLETED)
                .student(Student.builder().id(10L).build())
                .group(Group.builder().id(20L).build())
                .period("2024-01")
                .build();

        PaymentReadTo result = paymentMapper.toDto(payment);

        verify(enrichmentService).enrichPaymentDto(payment, result);
    }

    @Test
    void toDtoList() {
        List<Payment> payments = List.of(
                Payment.builder()
                        .id(1L)
                        .amount(new BigDecimal("100.00"))
                        .paymentType(PaymentType.CARD)
                        .status(PaymentStatus.COMPLETED)
                        .student(Student.builder().id(10L).build())
                        .period("2024-01")
                        .build(),
                Payment.builder()
                        .id(2L)
                        .amount(new BigDecimal("50.00"))
                        .paymentType(PaymentType.CARD)
                        .status(PaymentStatus.PENDING)
                        .student(Student.builder().id(20L).build())
                        .period("2024-02")
                        .build()
        );

        List<PaymentReadTo> result = paymentMapper.toDtoList(payments);

        assertThat(result).hasSize(2);

        PaymentReadTo firstDto = result.get(0);
        assertThat(firstDto.getId()).isEqualTo(1L);
        assertThat(firstDto.getAmount()).isEqualTo(new BigDecimal("100.00"));
        assertThat(firstDto.getPaymentType()).isEqualTo(PaymentType.CARD);
        assertThat(firstDto.getStatus()).isEqualTo(PaymentStatus.COMPLETED);
        assertThat(firstDto.getStudentId()).isEqualTo(10L);
        assertThat(firstDto.getPeriod()).isEqualTo("2024-01");

        PaymentReadTo secondDto = result.get(1);
        assertThat(secondDto.getId()).isEqualTo(2L);
        assertThat(secondDto.getAmount()).isEqualTo(new BigDecimal("50.00"));
        assertThat(secondDto.getPaymentType()).isEqualTo(PaymentType.CARD);
        assertThat(secondDto.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(secondDto.getStudentId()).isEqualTo(20L);
        assertThat(secondDto.getPeriod()).isEqualTo("2024-02");
    }

    @Test
    void toEntity() {
        PaymentUpdateTo dto = PaymentUpdateTo.builder()
                .amount(new BigDecimal("75.25"))
                .paymentDate(LocalDateTime.of(2024, 1, 20, 10, 0))
                .paymentType(PaymentType.CASH)
                .status(PaymentStatus.COMPLETED)
                .description("for january")
                .studentId(15L)
                .groupId(25L)
                .period("2024-01")
                .build();
        dto.setId(1L);

        Payment result = paymentMapper.toEntity(dto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isNull();
        assertThat(result.getAmount()).isEqualTo(new BigDecimal("75.25"));
        assertThat(result.getPaymentDate()).isEqualTo(LocalDateTime.of(2024, 1, 20, 10, 0));
        assertThat(result.getPaymentType()).isEqualTo(PaymentType.CASH);
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.COMPLETED);
        assertThat(result.getDescription()).isEqualTo("for january");
        assertThat(result.getPeriod()).isEqualTo("2024-01");

        assertThat(result.getStudent()).isNull();
        assertThat(result.getGroup()).isNull();
    }

    @Test
    void toEntityWithNullOptionalFields() {
        PaymentUpdateTo dto = PaymentUpdateTo.builder()
                .amount(new BigDecimal("60.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .studentId(10L)
                .period("2024-03")
                .paymentDate(null)
                .description(null)
                .groupId(null)
                .build();

        Payment result = paymentMapper.toEntity(dto);

        assertThat(result).isNotNull();
        assertThat(result.getAmount()).isEqualTo(new BigDecimal("60.00"));
        assertThat(result.getPaymentType()).isEqualTo(PaymentType.CARD);
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(result.getPeriod()).isEqualTo("2024-03");
        assertThat(result.getPaymentDate()).isNull();
        assertThat(result.getDescription()).isNull();
        assertThat(result.getStudent()).isNull();
        assertThat(result.getGroup()).isNull();
    }

    @Test
    void updateEntityFromDto() {
        PaymentUpdateTo dto = PaymentUpdateTo.builder()
                .amount(new BigDecimal("120.00"))
                .paymentDate(LocalDateTime.of(2024, 2, 1, 9, 0))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.COMPLETED)
                .description("Updated")
                .studentId(30L)
                .groupId(40L)
                .period("2024-02")
                .build();

        Payment existingEntity = Payment.builder()
                .id(1L)
                .amount(new BigDecimal("100.00"))
                .paymentDate(LocalDateTime.of(2024, 1, 15, 14, 30))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .description("Original")
                .student(Student.builder().id(10L).build())
                .group(Group.builder().id(20L).build())
                .period("2024-01")
                .build();

        paymentMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getAmount()).isEqualTo(new BigDecimal("120.00"));
        assertThat(existingEntity.getPaymentDate()).isEqualTo(LocalDateTime.of(2024, 2, 1, 9, 0));
        assertThat(existingEntity.getPaymentType()).isEqualTo(PaymentType.CARD);
        assertThat(existingEntity.getStatus()).isEqualTo(PaymentStatus.COMPLETED);
        assertThat(existingEntity.getDescription()).isEqualTo("Updated");
        assertThat(existingEntity.getPeriod()).isEqualTo("2024-02");

        assertThat(existingEntity.getId()).isEqualTo(1L);
        assertThat(existingEntity.getStudent()).isNotNull();
        assertThat(existingEntity.getStudent().getId()).isEqualTo(10L);
        assertThat(existingEntity.getGroup()).isNotNull();
        assertThat(existingEntity.getGroup().getId()).isEqualTo(20L);
    }

    @Test
    void updateEntityFromDtoWithNotFull() {
        PaymentUpdateTo dto = PaymentUpdateTo.builder()
                .amount(new BigDecimal("150.00"))
                .status(PaymentStatus.FAILED)
                .period("2024-03")
                .build();

        Payment existingEntity = Payment.builder()
                .id(1L)
                .amount(new BigDecimal("100.00"))
                .paymentDate(LocalDateTime.of(2024, 1, 15, 14, 30))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .description("Original")
                .student(Student.builder().id(10L).build())
                .period("2024-01")
                .build();

        paymentMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getAmount()).isEqualTo(new BigDecimal("150.00"));
        assertThat(existingEntity.getStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(existingEntity.getPeriod()).isEqualTo("2024-03");
        assertThat(existingEntity.getPaymentDate()).isEqualTo(LocalDateTime.of(2024, 1, 15, 14, 30));
        assertThat(existingEntity.getPaymentType()).isEqualTo(PaymentType.CARD);
        assertThat(existingEntity.getDescription()).isEqualTo("Original");
        assertThat(existingEntity.getStudent()).isNotNull();
    }

    @Test
    void updateEntityFromDtoWithNullDto() {
        Payment existingEntity = Payment.builder()
                .id(1L)
                .amount(new BigDecimal("100.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.COMPLETED)
                .student(Student.builder().id(10L).build())
                .period("2024-01")
                .build();

        paymentMapper.updateEntityFromDto(null, existingEntity);

        assertThat(existingEntity.getAmount()).isEqualTo(new BigDecimal("100.00"));
        assertThat(existingEntity.getPaymentType()).isEqualTo(PaymentType.CARD);
        assertThat(existingEntity.getStatus()).isEqualTo(PaymentStatus.COMPLETED);
        assertThat(existingEntity.getPeriod()).isEqualTo("2024-01");
    }

    @Test
    void updateEntityFromDtoWithEmptyDescription() {
        PaymentUpdateTo dto = PaymentUpdateTo.builder()
                .amount(new BigDecimal("100.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.COMPLETED)
                .description("")
                .studentId(10L)
                .period("2024-01")
                .build();

        Payment existingEntity = Payment.builder()
                .id(1L)
                .amount(new BigDecimal("50.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .description("Original description")
                .period("2024-01")
                .build();

        paymentMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getDescription()).isEmpty();
    }
}