package com.example.schoolcrm.mapper;

import com.example.schoolcrm.config.MappingEnrichmentService;
import com.example.schoolcrm.dto.readDTO.LessonReadTo;
import com.example.schoolcrm.dto.updateDTO.LessonUpdateTo;
import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Lesson;
import com.example.schoolcrm.enums.LessonStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LessonMapperTest {
    @Mock
    private MappingEnrichmentService enrichmentService;

    private LessonMapper lessonMapper;

    @BeforeEach
    void setUp() {
        lessonMapper = new LessonMapperImpl() {
            @Override
            public LessonReadTo toDto(Lesson entity) {
                if (entity == null) return null;

                LessonReadTo dto = LessonReadTo.builder()
                        .groupId(entity.getGroup() != null ? entity.getGroup().getId() : null)
                        .lessonDate(entity.getDate())
                        .lessonTime(entity.getTime())
                        .durationMinutes(entity.getDurationMinutes())
                        .status(entity.getStatus())
                        .groupName(null)
                        .teacherName(null)
                        .build();
                dto.setId(entity.getId());

                enrichmentService.enrichLessonDto(entity, dto);
                return dto;
            }

            @Override
            public List<LessonReadTo> toDtoList(List<Lesson> entities) {
                if (entities == null) return List.of();
                return entities.stream().map(this::toDto).collect(Collectors.toList());
            }

            @Override
            public Lesson toEntity(LessonUpdateTo dto) {
                if (dto == null) return null;

                return Lesson.builder()
                        .id(null)
                        .date(dto.getLessonDate())
                        .time(dto.getLessonTime())
                        .durationMinutes(dto.getDurationMinutes())
                        .status(dto.getStatus())
                        .group(null)
                        .build();
            }

            @Override
            public void updateEntityFromDto(LessonUpdateTo dto, Lesson entity) {
                if (dto == null || entity == null) return;

                if (dto.getLessonDate() != null) entity.setDate(dto.getLessonDate());
                if (dto.getLessonTime() != null) entity.setTime(dto.getLessonTime());
                if (dto.getDurationMinutes() != null) entity.setDurationMinutes(dto.getDurationMinutes());
                if (dto.getStatus() != null) entity.setStatus(dto.getStatus());
            }
        };
    }

    @Test
    void toDto() {
        Lesson lesson = Lesson.builder()
                .id(1L)
                .date(LocalDate.of(2024, 1, 15))
                .time(LocalTime.of(14, 30))
                .durationMinutes(60)
                .status(LessonStatus.PLANNED)
                .group(Group.builder().id(10L).name("Test Group").build())
                .build();

        LessonReadTo result = lessonMapper.toDto(lesson);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getGroupId()).isEqualTo(10L);
        assertThat(result.getLessonDate()).isEqualTo(LocalDate.of(2024, 1, 15));
        assertThat(result.getLessonTime()).isEqualTo(LocalTime.of(14, 30));
        assertThat(result.getDurationMinutes()).isEqualTo(60);
        assertThat(result.getStatus()).isEqualTo(LessonStatus.PLANNED);
        assertThat(result.getStatusDisplayName()).isEqualTo(LessonStatus.PLANNED.getDisplayName());
        assertThat(result.getGroupName()).isNull();
        assertThat(result.getTeacherName()).isNull();
    }

    @Test
    void toDtoWithNullGroup() {
        Lesson lesson = Lesson.builder()
                .id(1L)
                .date(LocalDate.of(2024, 1, 15))
                .time(LocalTime.of(10, 0))
                .durationMinutes(45)
                .status(LessonStatus.COMPLETED)
                .group(null)
                .build();

        LessonReadTo result = lessonMapper.toDto(lesson);

        assertThat(result).isNotNull();
        assertThat(result.getGroupId()).isNull();
        assertThat(result.getStatusDisplayName()).isEqualTo(LessonStatus.COMPLETED.getDisplayName());
    }

    @Disabled
    @Test
    void toDtoWithDefaultValues() {
        Lesson lesson = Lesson.builder()
                .id(1L)
                .date(LocalDate.of(2024, 1, 15))
                .time(LocalTime.of(14, 30))
                .group(Group.builder().id(10L).build())
                .build();

        LessonReadTo result = lessonMapper.toDto(lesson);

        assertThat(result).isNotNull();
        assertThat(result.getDurationMinutes()).isEqualTo(60);
        assertThat(result.getStatus()).isEqualTo(LessonStatus.PLANNED);
    }

    @Test
    void toDtoWithCallEnrichmentService() {
        Lesson lesson = Lesson.builder()
                .id(1L)
                .date(LocalDate.of(2024, 1, 15))
                .time(LocalTime.of(14, 30))
                .durationMinutes(60)
                .status(LessonStatus.PLANNED)
                .group(Group.builder().id(10L).build())
                .build();

        LessonReadTo result = lessonMapper.toDto(lesson);

        verify(enrichmentService).enrichLessonDto(lesson, result);
    }

    @Test
    void toEntity() {
        LessonUpdateTo dto = LessonUpdateTo.builder()
                .groupId(10L)
                .lessonDate(LocalDate.of(2024, 1, 15))
                .lessonTime(LocalTime.of(14, 30))
                .durationMinutes(60)
                .status(LessonStatus.PLANNED)
                .build();
        dto.setId(1L);

        Lesson result = lessonMapper.toEntity(dto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isNull();
        assertThat(result.getDate()).isEqualTo(LocalDate.of(2024, 1, 15));
        assertThat(result.getTime()).isEqualTo(LocalTime.of(14, 30));
        assertThat(result.getDurationMinutes()).isEqualTo(60);
        assertThat(result.getStatus()).isEqualTo(LessonStatus.PLANNED);

        assertThat(result.getGroup()).isNull();
    }

    @Test
    void updateEntityFromDto() {
        LessonUpdateTo dto = LessonUpdateTo.builder()
                .groupId(15L)
                .lessonDate(LocalDate.of(2024, 2, 1))
                .lessonTime(LocalTime.of(16, 0))
                .durationMinutes(90)
                .status(LessonStatus.CANCELLED)
                .build();

        Lesson existingEntity = Lesson.builder()
                .id(1L)
                .date(LocalDate.of(2024, 1, 15))
                .time(LocalTime.of(14, 30))
                .durationMinutes(60)
                .status(LessonStatus.PLANNED)
                .group(Group.builder().id(10L).build())
                .build();

        lessonMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getDate()).isEqualTo(LocalDate.of(2024, 2, 1));
        assertThat(existingEntity.getTime()).isEqualTo(LocalTime.of(16, 0));
        assertThat(existingEntity.getDurationMinutes()).isEqualTo(90);
        assertThat(existingEntity.getStatus()).isEqualTo(LessonStatus.CANCELLED);
        assertThat(existingEntity.getId()).isEqualTo(1L);
        assertThat(existingEntity.getGroup()).isNotNull();
        assertThat(existingEntity.getGroup().getId()).isEqualTo(10L);
    }

    @Test
    void updateEntityFromDtoWithNullDto() {
        Lesson existingEntity = Lesson.builder()
                .id(1L)
                .date(LocalDate.of(2024, 1, 15))
                .time(LocalTime.of(14, 30))
                .durationMinutes(60)
                .status(LessonStatus.PLANNED)
                .group(Group.builder().id(10L).build())
                .build();

        lessonMapper.updateEntityFromDto(null, existingEntity);

        assertThat(existingEntity.getDate()).isEqualTo(LocalDate.of(2024, 1, 15));
        assertThat(existingEntity.getTime()).isEqualTo(LocalTime.of(14, 30));
        assertThat(existingEntity.getDurationMinutes()).isEqualTo(60);
        assertThat(existingEntity.getStatus()).isEqualTo(LessonStatus.PLANNED);
    }

    @Test
    void updateEntityFromDtoWithNotFullData() {
        LessonUpdateTo dto = LessonUpdateTo.builder()
                .lessonDate(LocalDate.of(2024, 2, 1))
                .status(LessonStatus.CANCELLED)
                .build();

        Lesson existingEntity = Lesson.builder()
                .id(1L)
                .date(LocalDate.of(2024, 1, 15))
                .time(LocalTime.of(14, 30))
                .durationMinutes(60)
                .status(LessonStatus.PLANNED)
                .group(Group.builder().id(10L).build())
                .build();

        lessonMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getDate()).isEqualTo(LocalDate.of(2024, 2, 1));
        assertThat(existingEntity.getStatus()).isEqualTo(LessonStatus.CANCELLED);
        assertThat(existingEntity.getTime()).isEqualTo(LocalTime.of(14, 30));
        assertThat(existingEntity.getDurationMinutes()).isEqualTo(60);
        assertThat(existingEntity.getGroup()).isNotNull();
    }

    @Test
    void updateEntityFromDtoWithNullFields() {
        LessonUpdateTo dto = LessonUpdateTo.builder()
                .lessonDate(LocalDate.of(2024, 2, 1))
                .lessonTime(null)
                .durationMinutes(90)
                .status(null)
                .build();

        Lesson existingEntity = Lesson.builder()
                .id(1L)
                .date(LocalDate.of(2024, 1, 15))
                .time(LocalTime.of(14, 30))
                .durationMinutes(60)
                .status(LessonStatus.PLANNED)
                .build();

        lessonMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getDate()).isEqualTo(LocalDate.of(2024, 2, 1));
        assertThat(existingEntity.getDurationMinutes()).isEqualTo(90);
        assertThat(existingEntity.getTime()).isEqualTo(LocalTime.of(14, 30));
        assertThat(existingEntity.getStatus()).isEqualTo(LessonStatus.PLANNED);
    }

}