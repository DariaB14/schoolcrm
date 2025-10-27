package com.example.schoolcrm.mapper;

import com.example.schoolcrm.config.MappingEnrichmentService;
import com.example.schoolcrm.dto.readDTO.LessonReadTo;
import com.example.schoolcrm.dto.updateDTO.LessonUpdateTo;
import com.example.schoolcrm.entity.Lesson;
import org.mapstruct.*;

import java.util.List;

@Mapper(config = TimestampMapper.class, uses = {MappingEnrichmentService.class})
public interface LessonMapper {

    @Mapping(target = "groupId", source = "group.id")
    @Mapping(target = "groupName", ignore = true)
    @Mapping(target = "teacherName", ignore = true)
    LessonReadTo toDto(Lesson entity);

    @AfterMapping
    default void enrichLessonDto(Lesson lesson, @MappingTarget LessonReadTo dto,
                                 @Context MappingEnrichmentService enrichmentService) {
        enrichmentService.enrichLessonDto(lesson, dto);
    }

    List<LessonReadTo> toDtoList(List<Lesson> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "group", ignore = true)
    Lesson toEntity(LessonUpdateTo dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "group", ignore = true)
    void updateEntityFromDto(LessonUpdateTo dto, @MappingTarget Lesson entity);
}