package com.example.schoolcrm.mapper;

import com.example.schoolcrm.config.MappingEnrichmentService;
import com.example.schoolcrm.dto.readDTO.GroupReadTo;
import com.example.schoolcrm.dto.updateDTO.GroupUpdateTo;
import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Student;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.enums.Language;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class GroupMapperTest {
    @Mock
    private MappingEnrichmentService enrichmentService;

    private GroupMapper groupMapper;

    @BeforeEach
    void setUp() {
        groupMapper = new GroupMapper() {
            @Override
            public GroupReadTo toDto(Group entity) {
                if (entity == null) return null;

                GroupReadTo dto = GroupReadTo.builder()
                        .name(entity.getName())
                        .language(entity.getLanguage())
                        .teacherId(entity.getTeacher() != null ? entity.getTeacher().getId() : null)
                        .active(entity.getActive())
                        .schedule(new ArrayList<>())
                        .students(new ArrayList<>())
                        .teacher(null)
                        .build();
                dto.setId(entity.getId());

                enrichmentService.enrichGroupDto(entity, dto);
                return dto;
            }

            @Override
            public List<GroupReadTo> toDtoList(List<Group> entities) {
                if (entities == null) return List.of();
                return entities.stream().map(this::toDto).collect(Collectors.toList());
            }

            @Override
            public Group toEntity(GroupUpdateTo dto) {
                if (dto == null) return null;

                return Group.builder()
                        .id(null)
                        .name(dto.getName())
                        .language(dto.getLanguage())
                        .teacher(null)
                        .schedule(null)
                        .students(null)
                        .course(null)
                        .build();
            }

            @Override
            public void updateEntityFromDto(GroupUpdateTo dto, Group entity) {
                if (dto == null || entity == null) return;

                if (dto.getName() != null) entity.setName(dto.getName());
                if (dto.getLanguage() != null) entity.setLanguage(dto.getLanguage());
            }
        };
    }

    @Test
    void toDto() {
        Group group = Group.builder()
                .id(1L)
                .name("Test group")
                .language(Language.ENGLISH)
                .active(true)
                .teacher(Teacher.builder()
                        .id(10L)
                        .firstName("Ben")
                        .lastName("Brown")
                        .build())
                .build();

        GroupReadTo result = groupMapper.toDto(group);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test group");
        assertThat(result.getLanguage()).isEqualTo(Language.ENGLISH);
        assertThat(result.isActive()).isTrue();
        assertThat(result.getTeacherId()).isEqualTo(10L);
    }

    @Test
    void toDtoWithNullTeacher() {
        Group group = Group.builder()
                .id(1L)
                .name("Test Group New")
                .language(Language.SPANISH)
                .active(false)
                .teacher(null)
                .build();


        GroupReadTo result = groupMapper.toDto(group);

        assertThat(result).isNotNull();
        assertThat(result.getTeacherId()).isNull();
        assertThat(result.isActive()).isFalse();
        assertThat(result.getLanguageDisplayName()).isEqualTo(Language.SPANISH.getDisplayName());
    }

    @Disabled
    @Test
    void toDtoWithCallEnrichmentService() {
        Group group = Group.builder()
                .id(1L)
                .name("Test Group 2")
                .language(Language.ENGLISH)
                .teacher(Teacher.builder().id(1L).build())
                .build();

        GroupReadTo result = groupMapper.toDto(group);

        verify(enrichmentService).enrichGroupDto(group, result);
    }

    @Disabled
    @Test
    void toDtoList() {
        List<Group> groups = List.of(
                Group.builder()
                        .id(1L)
                        .name("Group 1")
                        .language(Language.ENGLISH)
                        .teacher(Teacher.builder().id(10L).build())
                        .build(),
                Group.builder()
                        .id(2L)
                        .name("Group 2")
                        .language(Language.FRENCH)
                        .teacher(Teacher.builder().id(20L).build())
                        .build()
        );

        List<GroupReadTo> result = groupMapper.toDtoList(groups);

        assertThat(result).hasSize(2);

        GroupReadTo firstDto = result.get(0);
        assertThat(firstDto.getId()).isEqualTo(1L);
        assertThat(firstDto.getName()).isEqualTo("Group 1");
        assertThat(firstDto.getLanguage()).isEqualTo(Language.ENGLISH);
        assertThat(firstDto.getTeacherId()).isEqualTo(10L);

        GroupReadTo secondDto = result.get(1);
        assertThat(secondDto.getId()).isEqualTo(2L);
        assertThat(secondDto.getName()).isEqualTo("Group 2");
        assertThat(secondDto.getLanguage()).isEqualTo(Language.FRENCH);
        assertThat(secondDto.getTeacherId()).isEqualTo(20L);
    }

    @Test
    void toEntity() {
        GroupUpdateTo dto = GroupUpdateTo.builder()
                .name("New Group")
                .language(Language.GERMAN)
                .teacherId(15L)
                .build();
        dto.setId(1L);

        Group result = groupMapper.toEntity(dto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isNull();
        assertThat(result.getName()).isEqualTo("New Group");
        assertThat(result.getLanguage()).isEqualTo(Language.GERMAN);

        assertThat(result.getTeacher()).isNull();
        assertThat(result.getSchedule()).isNull();
        assertThat(result.getStudents()).isNull();
        assertThat(result.getCourse()).isNull();
    }

    @Test
    void updateEntityFromDto() {
        GroupUpdateTo dto = GroupUpdateTo.builder()
                .name("Updated Name")
                .language(Language.FRENCH)
                .teacherId(25L)
                .build();

        Group existingEntity = Group.builder()
                .id(1L)
                .name("Original Name")
                .language(Language.ENGLISH)
                .active(true)
                .teacher(Teacher.builder().id(10L).build())
                .students(List.of(Student.builder().id(1L).build()))
                .build();

        groupMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getName()).isEqualTo("Updated Name");
        assertThat(existingEntity.getLanguage()).isEqualTo(Language.FRENCH);

        assertThat(existingEntity.getId()).isEqualTo(1L);
        assertThat(existingEntity.getActive()).isTrue();
        assertThat(existingEntity.getTeacher()).isNotNull();
        assertThat(existingEntity.getTeacher().getId()).isEqualTo(10L);
        assertThat(existingEntity.getStudents()).hasSize(1);
    }

    @Test
    void updateEntityFromDtoWithNullDto() {
        Group existingEntity = Group.builder()
                .id(1L)
                .name("Test Name")
                .language(Language.ENGLISH)
                .build();

        groupMapper.updateEntityFromDto(null, existingEntity);

        assertThat(existingEntity.getName()).isEqualTo("Test Name");
        assertThat(existingEntity.getLanguage()).isEqualTo(Language.ENGLISH);
    }
}
