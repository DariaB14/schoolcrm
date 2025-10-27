package com.example.schoolcrm.mapper;

import com.example.schoolcrm.config.MappingEnrichmentService;
import com.example.schoolcrm.dto.readDTO.ParentReadTo;
import com.example.schoolcrm.dto.readDTO.PaymentReadTo;
import com.example.schoolcrm.dto.updateDTO.ParentUpdateTo;
import com.example.schoolcrm.dto.updateDTO.PaymentUpdateTo;
import com.example.schoolcrm.entity.Parent;
import com.example.schoolcrm.entity.Payment;
import org.mapstruct.*;

import java.util.Collections;
import java.util.List;

@Mapper(config = TimestampMapper.class, uses = {MappingEnrichmentService.class})
public interface ParentMapper {

    @Mapping(target = "children", ignore = true)
    ParentReadTo toDto(Parent entity);

    @AfterMapping
    default void enrichParentDto(Parent parent, @MappingTarget ParentReadTo dto,
                                 @Context MappingEnrichmentService enrichmentService) {
        enrichmentService.enrichParentDto(parent, dto);
    }

    List<ParentReadTo> toDtoList(List<Parent> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "students", ignore = true)
    Parent toEntity(ParentUpdateTo dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "students", ignore = true)
    void updateEntityFromDto(ParentUpdateTo dto, @MappingTarget Parent entity);

}

