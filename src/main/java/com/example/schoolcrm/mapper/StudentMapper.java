package com.example.schoolcrm.mapper;

import com.example.schoolcrm.config.MappingEnrichmentService;
import com.example.schoolcrm.dto.readDTO.StudentReadTo;
import com.example.schoolcrm.dto.updateDTO.StudentUpdateTo;
import com.example.schoolcrm.entity.Student;
import org.mapstruct.*;

import java.util.List;

@Mapper(config = TimestampMapper.class, uses = {MappingEnrichmentService.class})
public interface StudentMapper {

    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "groups", ignore = true)
    @Mapping(target = "parent", ignore = true)
    StudentReadTo toDto(Student entity);

    @AfterMapping
    default void enrichStudentDto(Student student, @MappingTarget StudentReadTo dto,
                                  @Context MappingEnrichmentService enrichmentService) {
        enrichmentService.enrichStudentDto(student, dto);
    }

    List<StudentReadTo> toDtoList(List<Student> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "groups", ignore = true)
    Student toEntity(StudentUpdateTo dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "groups", ignore = true)
    void updateEntityFromDto(StudentUpdateTo dto, @MappingTarget Student entity);
}
