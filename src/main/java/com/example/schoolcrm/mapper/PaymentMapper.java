package com.example.schoolcrm.mapper;

import com.example.schoolcrm.config.MappingEnrichmentService;
import com.example.schoolcrm.dto.readDTO.PaymentReadTo;
import com.example.schoolcrm.dto.updateDTO.PaymentUpdateTo;
import com.example.schoolcrm.entity.Payment;
import org.mapstruct.*;

import java.util.List;

@Mapper(config = TimestampMapper.class, uses = {MappingEnrichmentService.class})
public interface PaymentMapper {

    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", ignore = true)
    @Mapping(target = "groupId", source = "group.id")
    @Mapping(target = "groupName", ignore = true)
    PaymentReadTo toDto(Payment entity);

    @AfterMapping
    default void enrichPaymentDto(Payment payment, @MappingTarget PaymentReadTo dto,
                                  @Context MappingEnrichmentService enrichmentService) {
        enrichmentService.enrichPaymentDto(payment, dto);
    }

    List<PaymentReadTo> toDtoList(List<Payment> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "student", ignore = true)
    @Mapping(target = "group", ignore = true)
    Payment toEntity(PaymentUpdateTo dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "student", ignore = true)
    @Mapping(target = "group", ignore = true)
    void updateEntityFromDto(PaymentUpdateTo dto, @MappingTarget Payment entity);
}
