package com.example.schoolcrm.mapper;

import com.example.schoolcrm.config.MappingEnrichmentService;
import com.example.schoolcrm.dto.readDTO.TeacherReadTo;
import com.example.schoolcrm.dto.updateDTO.TeacherUpdateTo;
import com.example.schoolcrm.entity.Teacher;
import org.mapstruct.*;

import java.util.List;

@Mapper(config = TimestampMapper.class, uses = {MappingEnrichmentService.class})
public interface TeacherMapper {

    @Mapping(target = "groups", ignore = true)
    TeacherReadTo toDto(Teacher entity);

    @AfterMapping
    default void enrichTeacherDto(Teacher teacher, @MappingTarget TeacherReadTo dto,
                                  @Context MappingEnrichmentService enrichmentService) {
        enrichmentService.enrichTeacherDto(teacher, dto);
    }

    List<TeacherReadTo> toDtoList(List<Teacher> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "groups", ignore = true)
    Teacher toEntity(TeacherUpdateTo dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "groups", ignore = true)
    void updateEntityFromDto(TeacherUpdateTo dto, @MappingTarget Teacher entity);
}
