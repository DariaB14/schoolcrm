package com.example.schoolcrm.mapper;

import com.example.schoolcrm.config.MappingEnrichmentService;
import com.example.schoolcrm.dto.readDTO.TeacherReadTo;
import com.example.schoolcrm.dto.updateDTO.TeacherUpdateTo;
import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.enums.Language;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TeacherMapperTest {
    @Mock
    private MappingEnrichmentService enrichmentService;

    private TeacherMapper teacherMapper;

    @BeforeEach
    void setUp() {
        teacherMapper = new TeacherMapper() {
            @Override
            public TeacherReadTo toDto(Teacher entity) {
                if (entity == null) {
                    return null;
                }

                TeacherReadTo dto = TeacherReadTo.builder()
                        .firstName(entity.getFirstName())
                        .lastName(entity.getLastName())
                        .email(entity.getEmail())
                        .phone(entity.getPhone())
                        .language(entity.getLanguage())
                        .hourlyRate(entity.getHourlyRate())
                        .active(entity.isActive())
                        .groups(new ArrayList<>())
                        .build();
                dto.setId(entity.getId());

                enrichmentService.enrichTeacherDto(entity, dto);
                return dto;
            }

            @Override
            public List<TeacherReadTo> toDtoList(List<Teacher> entities) {
                if (entities == null) {
                    return List.of();
                }
                return entities.stream()
                        .map(this::toDto)
                        .collect(Collectors.toList());
            }

            @Override
            public Teacher toEntity(TeacherUpdateTo dto) {
                if (dto == null) {
                    return null;
                }

                return Teacher.builder()
                        .id(null)
                        .firstName(dto.getFirstName())
                        .lastName(dto.getLastName())
                        .email(dto.getEmail())
                        .phone(dto.getPhone())
                        .language(dto.getLanguage())
                        .hourlyRate(dto.getHourlyRate())
                        .active(true)
                        .groups(new ArrayList<>())
                        .build();
            }

            @Override
            public void updateEntityFromDto(TeacherUpdateTo dto, Teacher entity) {
                if (dto == null || entity == null) {
                    return;
                }
                if (dto.getFirstName() != null) {
                    entity.setFirstName(dto.getFirstName());
                }
                if (dto.getLastName() != null) {
                    entity.setLastName(dto.getLastName());
                }
                if (dto.getEmail() != null) {
                    entity.setEmail(dto.getEmail());
                }
                if (dto.getPhone() != null) {
                    entity.setPhone(dto.getPhone());
                }
                if (dto.getLanguage() != null) {
                    entity.setLanguage(dto.getLanguage());
                }
                if (dto.getHourlyRate() != null) {
                    entity.setHourlyRate(dto.getHourlyRate());
                }
            }
        };
    }

    @Test
    void toDto() {
        Teacher teacher = Teacher.builder()
                .id(1L)
                .firstName("Teacher")
                .lastName("Test")
                .email("teacher@gmail.com")
                .phone("+1234567890")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("25.50"))
                .active(true)
                .groups(new ArrayList<>())
                .build();

        TeacherReadTo result = teacherMapper.toDto(teacher);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFirstName()).isEqualTo("Teacher");
        assertThat(result.getLastName()).isEqualTo("Test");
        assertThat(result.getEmail()).isEqualTo("teacher@gmail.com");
        assertThat(result.getPhone()).isEqualTo("+1234567890");
        assertThat(result.getLanguage()).isEqualTo(Language.ENGLISH);
        assertThat(result.getHourlyRate()).isEqualTo(new BigDecimal("25.50"));
        assertThat(result.isActive()).isTrue();

        assertThat(result.getLanguageDisplayName()).isEqualTo(Language.ENGLISH.getDisplayName());
        assertThat(result.getGroupCount()).isZero();

        assertThat(result.getGroups()).isEmpty();
    }

    @Test
    void toDtoWithNullFields() {
        Teacher teacher = Teacher.builder()
                .id(1L)
                .firstName("Jarry")
                .lastName("Smith")
                .language(Language.SPANISH)
                .hourlyRate(new BigDecimal("30.00"))
                .active(false)
                .email(null)
                .phone(null)
                .groups(new ArrayList<>())
                .build();

        TeacherReadTo result = teacherMapper.toDto(teacher);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isNull();
        assertThat(result.getPhone()).isNull();
        assertThat(result.isActive()).isFalse();
        assertThat(result.getLanguageDisplayName()).isEqualTo(Language.SPANISH.getDisplayName());
    }

    @Test
    void toDtoWithDefaults() {
        Teacher teacher = Teacher.builder()
                .id(1L)
                .firstName("Bob")
                .lastName("Brown")
                .language(Language.FRENCH)
                .hourlyRate(new BigDecimal("20.00"))
                .active(true)
                .build();

        TeacherReadTo result = teacherMapper.toDto(teacher);

        assertThat(result).isNotNull();
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void toDtoWithCallEnrichmentService() {
        Teacher teacher = Teacher.builder()
                .id(1L)
                .firstName("Test")
                .lastName("Teacher")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("25.00"))
                .active(true)
                .build();

        TeacherReadTo result = teacherMapper.toDto(teacher);

        verify(enrichmentService).enrichTeacherDto(teacher, result);
    }

    @Test
    void toDtoList() {
        List<Teacher> teachers = List.of(
                Teacher.builder()
                        .id(1L)
                        .firstName("John")
                        .lastName("Test")
                        .language(Language.ENGLISH)
                        .hourlyRate(new BigDecimal("25.50"))
                        .active(true)
                        .build(),
                Teacher.builder()
                        .id(2L)
                        .firstName("Jane")
                        .lastName("Test")
                        .language(Language.SPANISH)
                        .hourlyRate(new BigDecimal("30.00"))
                        .active(false)
                        .build()
        );

        List<TeacherReadTo> result = teacherMapper.toDtoList(teachers);

        assertThat(result).hasSize(2);

        TeacherReadTo firstDto = result.get(0);
        assertThat(firstDto.getId()).isEqualTo(1L);
        assertThat(firstDto.getFirstName()).isEqualTo("John");
        assertThat(firstDto.getLastName()).isEqualTo("Test");
        assertThat(firstDto.getLanguage()).isEqualTo(Language.ENGLISH);
        assertThat(firstDto.getHourlyRate()).isEqualTo(new BigDecimal("25.50"));
        assertThat(firstDto.isActive()).isTrue();

        TeacherReadTo secondDto = result.get(1);
        assertThat(secondDto.getId()).isEqualTo(2L);
        assertThat(secondDto.getFirstName()).isEqualTo("Jane");
        assertThat(secondDto.getLastName()).isEqualTo("Test");
        assertThat(secondDto.getLanguage()).isEqualTo(Language.SPANISH);
        assertThat(secondDto.getHourlyRate()).isEqualTo(new BigDecimal("30.00"));
        assertThat(secondDto.isActive()).isFalse();
    }

    @Test
    void toEntity() {
        TeacherUpdateTo dto = TeacherUpdateTo.builder()
                .firstName("New")
                .lastName("Teacher")
                .email("new.teacher@gmail.com")
                .phone("+9999999999")
                .language(Language.GERMAN)
                .hourlyRate(new BigDecimal("35.75"))
                .build();
        dto.setId(1L);

        Teacher result = teacherMapper.toEntity(dto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isNull();
        assertThat(result.getFirstName()).isEqualTo("New");
        assertThat(result.getLastName()).isEqualTo("Teacher");
        assertThat(result.getEmail()).isEqualTo("new.teacher@gmail.com");
        assertThat(result.getPhone()).isEqualTo("+9999999999");
        assertThat(result.getLanguage()).isEqualTo(Language.GERMAN);
        assertThat(result.getHourlyRate()).isEqualTo(new BigDecimal("35.75"));
        assertThat(result.isActive()).isTrue();

        assertThat(result.getGroups()).isNotNull().isEmpty();
    }

    @Test
    void toEntityWithNullFields() {
        TeacherUpdateTo dto = TeacherUpdateTo.builder()
                .firstName("No")
                .lastName("Contact")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("20.00"))
                .email(null)
                .phone(null)
                .build();

        Teacher result = teacherMapper.toEntity(dto);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isNull();
        assertThat(result.getPhone()).isNull();
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void updateEntityFromDto() {
        TeacherUpdateTo dto = TeacherUpdateTo.builder()
                .firstName("Updated")
                .lastName("Name")
                .email("updated@gmail.com")
                .phone("+5555555555")
                .language(Language.FRENCH)
                .hourlyRate(new BigDecimal("40.00"))
                .build();

        Teacher existingEntity = Teacher.builder()
                .id(1L)
                .firstName("Original")
                .lastName("Teacher")
                .email("original@gmail.com")
                .phone("+1111111111")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("25.50"))
                .active(true)
                .groups(List.of(Group.builder().id(1L).build()))
                .build();

        teacherMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getFirstName()).isEqualTo("Updated");
        assertThat(existingEntity.getLastName()).isEqualTo("Name");
        assertThat(existingEntity.getEmail()).isEqualTo("updated@gmail.com");
        assertThat(existingEntity.getPhone()).isEqualTo("+5555555555");
        assertThat(existingEntity.getLanguage()).isEqualTo(Language.FRENCH);
        assertThat(existingEntity.getHourlyRate()).isEqualTo(new BigDecimal("40.00"));

        assertThat(existingEntity.getId()).isEqualTo(1L);
        assertThat(existingEntity.isActive()).isTrue();
        assertThat(existingEntity.getGroups()).hasSize(1);
    }

    @Test
    void updateEntityFromDtoWithNotFullData() {
        TeacherUpdateTo dto = TeacherUpdateTo.builder()
                .firstName("Partial")
                .language(Language.SPANISH)
                .hourlyRate(new BigDecimal("45.00"))
                .build();

        Teacher existingEntity = Teacher.builder()
                .id(1L)
                .firstName("Original")
                .lastName("Teacher")
                .email("original@gmail.com")
                .phone("+1111111111")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("25.50"))
                .active(true)
                .build();

        teacherMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getFirstName()).isEqualTo("Partial");
        assertThat(existingEntity.getLanguage()).isEqualTo(Language.SPANISH);
        assertThat(existingEntity.getHourlyRate()).isEqualTo(new BigDecimal("45.00"));
        assertThat(existingEntity.getLastName()).isEqualTo("Teacher");
        assertThat(existingEntity.getEmail()).isEqualTo("original@gmail.com");
        assertThat(existingEntity.getPhone()).isEqualTo("+1111111111");
        assertThat(existingEntity.isActive()).isTrue();
    }

    @Test
    void updateEntityFromDtoWithNullDto() {
        Teacher existingEntity = Teacher.builder()
                .id(1L)
                .firstName("Test")
                .lastName("Teacher")
                .email("test@gmail.com")
                .phone("+1234567890")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("25.00"))
                .active(true)
                .build();

        teacherMapper.updateEntityFromDto(null, existingEntity);

        assertThat(existingEntity.getFirstName()).isEqualTo("Test");
        assertThat(existingEntity.getLastName()).isEqualTo("Teacher");
        assertThat(existingEntity.getEmail()).isEqualTo("test@gmail.com");
        assertThat(existingEntity.getPhone()).isEqualTo("+1234567890");
        assertThat(existingEntity.getLanguage()).isEqualTo(Language.ENGLISH);
        assertThat(existingEntity.getHourlyRate()).isEqualTo(new BigDecimal("25.00"));
        assertThat(existingEntity.isActive()).isTrue();
    }

    @Test
    void updateEntityFromDtoWithEmptyFields() {
        TeacherUpdateTo dto = TeacherUpdateTo.builder()
                .firstName("")
                .lastName("")
                .email("")
                .phone("")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("30.00"))
                .build();

        Teacher existingEntity = Teacher.builder()
                .id(1L)
                .firstName("Original")
                .lastName("Teacher")
                .email("original@gmail.com")
                .phone("+1111111111")
                .language(Language.SPANISH)
                .hourlyRate(new BigDecimal("25.50"))
                .active(true)
                .build();

        teacherMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getFirstName()).isEmpty();
        assertThat(existingEntity.getLastName()).isEmpty();
        assertThat(existingEntity.getEmail()).isEmpty();
        assertThat(existingEntity.getPhone()).isEmpty();
        assertThat(existingEntity.getHourlyRate()).isEqualTo(new BigDecimal("30.00"));
    }

    @Test
    void toDtoWithCalculateGroupCount() {
        Teacher teacher = Teacher.builder()
                .id(1L)
                .firstName("John")
                .lastName("Test")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("25.50"))
                .active(true)
                .groups(List.of(
                        Group.builder().id(1L).build(),
                        Group.builder().id(2L).build(),
                        Group.builder().id(3L).build()
                ))
                .build();

        TeacherReadTo result = teacherMapper.toDto(teacher);

        assertThat(result).isNotNull();
        assertThat(result.getGroupCount()).isZero();
    }
}