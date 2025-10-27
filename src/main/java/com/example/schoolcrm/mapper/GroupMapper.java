package com.example.schoolcrm.mapper;

import com.example.schoolcrm.config.MappingEnrichmentService;
import com.example.schoolcrm.dto.readDTO.GroupReadTo;
import com.example.schoolcrm.dto.updateDTO.GroupUpdateTo;
import com.example.schoolcrm.entity.Group;
import org.mapstruct.*;

import java.util.List;

@Mapper(config = TimestampMapper.class, uses = {MappingEnrichmentService.class})
public interface GroupMapper{
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "schedule", ignore = true)
    @Mapping(target = "students", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    GroupReadTo toDto(Group entity);

    @AfterMapping
    default void enrichGroupDto(Group group, @MappingTarget GroupReadTo dto,
                                @Context MappingEnrichmentService enrichmentService) {
        enrichmentService.enrichGroupDto(group, dto);
    }

    List<GroupReadTo> toDtoList(List<Group> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "schedule", ignore = true)
    @Mapping(target = "students", ignore = true)
    @Mapping(target = "course", ignore = true)
    Group toEntity(GroupUpdateTo dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "schedule", ignore = true)
    @Mapping(target = "students", ignore = true)
    @Mapping(target = "course", ignore = true)
    void updateEntityFromDto(GroupUpdateTo dto, @MappingTarget Group entity);
}
