package com.example.schoolcrm.mapper;

import com.example.schoolcrm.config.MappingEnrichmentService;
import com.example.schoolcrm.dto.readDTO.StudentReadTo;
import com.example.schoolcrm.dto.updateDTO.StudentUpdateTo;
import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Parent;
import com.example.schoolcrm.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class StudentMapperTest {
    @Mock
    private MappingEnrichmentService enrichmentService;

    private StudentMapper studentMapper;

    @BeforeEach
    void setUp() {
        studentMapper = new StudentMapper() {
            @Override
            public StudentReadTo toDto(Student entity) {
                if (entity == null) {
                    return null;
                }

                StudentReadTo dto = StudentReadTo.builder()
                        .firstName(entity.getFirstName())
                        .lastName(entity.getLastName())
                        .birthDate(entity.getBirthDate())
                        .email(entity.getEmail())
                        .phone(entity.getPhone())
                        .isChild(entity.getIsChild())
                        .active(entity.getActive())
                        .parentId(entity.getParent() != null ? entity.getParent().getId() : null)
                        .parent(null)
                        .groups(new ArrayList<>())
                        .build();
                dto.setId(entity.getId());

                enrichmentService.enrichStudentDto(entity, dto);
                return dto;
            }

            @Override
            public List<StudentReadTo> toDtoList(List<Student> entities) {
                if (entities == null) {
                    return List.of();
                }
                return entities.stream()
                        .map(this::toDto)
                        .collect(Collectors.toList());
            }

            @Override
            public Student toEntity(StudentUpdateTo dto) {
                if (dto == null) {
                    return null;
                }

                return Student.builder()
                        .id(null)
                        .firstName(dto.getFirstName())
                        .lastName(dto.getLastName())
                        .birthDate(dto.getBirthDate())
                        .email(dto.getEmail())
                        .phone(dto.getPhone())
                        .isChild(dto.isChild())
                        .active(true)
                        .parent(null)
                        .groups(new ArrayList<>())
                        .build();
            }

            @Override
            public void updateEntityFromDto(StudentUpdateTo dto, Student entity) {
                if (dto == null || entity == null) {
                    return;
                }
                if (dto.getFirstName() != null) {
                    entity.setFirstName(dto.getFirstName());
                }
                if (dto.getLastName() != null) {
                    entity.setLastName(dto.getLastName());
                }
                if (dto.getBirthDate() != null) {
                    entity.setBirthDate(dto.getBirthDate());
                }
                if (dto.getEmail() != null) {
                    entity.setEmail(dto.getEmail());
                }
                if (dto.getPhone() != null) {
                    entity.setPhone(dto.getPhone());
                }
                entity.setIsChild(dto.isChild());
            }
        };
    }

    @Test
    void toDto() {
        Student student = Student.builder()
                .id(1L)
                .firstName("Student")
                .lastName("Test")
                .birthDate(LocalDate.of(2010, 5, 15))
                .email("test@gmail.com")
                .phone("+1234567890")
                .isChild(true)
                .active(true)
                .parent(Parent.builder().id(10L).build())
                .groups(new ArrayList<>())
                .build();

        StudentReadTo result = studentMapper.toDto(student);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFirstName()).isEqualTo("Student");
        assertThat(result.getLastName()).isEqualTo("Test");
        assertThat(result.getBirthDate()).isEqualTo(LocalDate.of(2010, 5, 15));
        assertThat(result.getEmail()).isEqualTo("test@gmail.com");
        assertThat(result.getPhone()).isEqualTo("+1234567890");
        assertThat(result.isChild()).isTrue();
        assertThat(result.isActive()).isTrue();
        assertThat(result.getParentId()).isEqualTo(10L);

        assertThat(result.getParent()).isNull();
        assertThat(result.getGroups()).isEmpty();
    }

    @Test
    void toDtoWithNullFields() {
        Student student = Student.builder()
                .id(1L)
                .firstName("Alice")
                .lastName("Test")
                .birthDate(LocalDate.of(2012, 8, 20))
                .isChild(false)
                .active(false)
                .email(null)
                .phone(null)
                .parent(null)
                .groups(new ArrayList<>())
                .build();

        StudentReadTo result = studentMapper.toDto(student);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isNull();
        assertThat(result.getPhone()).isNull();
        assertThat(result.getParentId()).isNull();
        assertThat(result.isChild()).isFalse();
        assertThat(result.isActive()).isFalse();
    }

    @Test
    void toDtoWithCallEnrichmentService() {
        Student student = Student.builder()
                .id(1L)
                .firstName("Test")
                .lastName("Student")
                .birthDate(LocalDate.of(2010, 1, 1))
                .isChild(true)
                .active(true)
                .parent(Parent.builder().id(10L).build())
                .build();

        StudentReadTo result = studentMapper.toDto(student);

        verify(enrichmentService).enrichStudentDto(student, result);
    }

    @Test
    void toDtoList() {
        List<Student> students = List.of(
                Student.builder()
                        .id(1L)
                        .firstName("John")
                        .lastName("White")
                        .birthDate(LocalDate.of(2010, 5, 15))
                        .isChild(true)
                        .active(true)
                        .parent(Parent.builder().id(10L).build())
                        .build(),
                Student.builder()
                        .id(2L)
                        .firstName("Jill")
                        .lastName("Potter")
                        .birthDate(LocalDate.of(2012, 8, 20))
                        .isChild(false)
                        .active(false)
                        .parent(Parent.builder().id(20L).build())
                        .build()
        );

        List<StudentReadTo> result = studentMapper.toDtoList(students);

        assertThat(result).hasSize(2);

        StudentReadTo firstDto = result.get(0);
        assertThat(firstDto.getId()).isEqualTo(1L);
        assertThat(firstDto.getFirstName()).isEqualTo("John");
        assertThat(firstDto.getLastName()).isEqualTo("White");
        assertThat(firstDto.getBirthDate()).isEqualTo(LocalDate.of(2010, 5, 15));
        assertThat(firstDto.isChild()).isTrue();
        assertThat(firstDto.isActive()).isTrue();
        assertThat(firstDto.getParentId()).isEqualTo(10L);

        StudentReadTo secondDto = result.get(1);
        assertThat(secondDto.getId()).isEqualTo(2L);
        assertThat(secondDto.getFirstName()).isEqualTo("Jill");
        assertThat(secondDto.getLastName()).isEqualTo("Potter");
        assertThat(secondDto.getBirthDate()).isEqualTo(LocalDate.of(2012, 8, 20));
        assertThat(secondDto.isChild()).isFalse();
        assertThat(secondDto.isActive()).isFalse();
        assertThat(secondDto.getParentId()).isEqualTo(20L);
    }

    @Test
    void toEntity() {
        StudentUpdateTo dto = StudentUpdateTo.builder()
                .firstName("New")
                .lastName("Student")
                .birthDate(LocalDate.of(2011, 6, 25))
                .email("new.student@gmail.com")
                .phone("+9999999999")
                .isChild(true)
                .parentId(15L)
                .build();
        dto.setId(1L);

        Student result = studentMapper.toEntity(dto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isNull();
        assertThat(result.getFirstName()).isEqualTo("New");
        assertThat(result.getLastName()).isEqualTo("Student");
        assertThat(result.getBirthDate()).isEqualTo(LocalDate.of(2011, 6, 25));
        assertThat(result.getEmail()).isEqualTo("new.student@gmail.com");
        assertThat(result.getPhone()).isEqualTo("+9999999999");
        assertThat(result.getIsChild()).isTrue();
        assertThat(result.getActive()).isTrue();

        assertThat(result.getParent()).isNull();
        assertThat(result.getGroups()).isNotNull().isEmpty();
    }

    @Test
    void toEntityWithNullFields() {
        StudentUpdateTo dto = StudentUpdateTo.builder()
                .firstName("No")
                .lastName("Contact")
                .birthDate(LocalDate.of(2010, 1, 1))
                .isChild(false)
                .email(null)
                .phone(null)
                .parentId(null)
                .build();

        Student result = studentMapper.toEntity(dto);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isNull();
        assertThat(result.getPhone()).isNull();
        assertThat(result.getParent()).isNull();
        assertThat(result.getIsChild()).isFalse();
        assertThat(result.getActive()).isTrue();
    }

    @Test
    void updateEntityFromDto() {
        StudentUpdateTo dto = StudentUpdateTo.builder()
                .firstName("Updated")
                .lastName("Name")
                .birthDate(LocalDate.of(2012, 12, 12))
                .email("updated@gmail.com")
                .phone("+5555555555")
                .isChild(false)
                .parentId(25L)
                .build();

        Student existingEntity = Student.builder()
                .id(1L)
                .firstName("Original")
                .lastName("Student")
                .birthDate(LocalDate.of(2010, 5, 15))
                .email("original@gmail.com")
                .phone("+1111111111")
                .isChild(true)
                .active(true)
                .parent(Parent.builder().id(10L).build())
                .groups(List.of(Group.builder().id(1L).build()))
                .build();

        studentMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getFirstName()).isEqualTo("Updated");
        assertThat(existingEntity.getLastName()).isEqualTo("Name");
        assertThat(existingEntity.getBirthDate()).isEqualTo(LocalDate.of(2012, 12, 12));
        assertThat(existingEntity.getEmail()).isEqualTo("updated@gmail.com");
        assertThat(existingEntity.getPhone()).isEqualTo("+5555555555");
        assertThat(existingEntity.getIsChild()).isFalse();

        assertThat(existingEntity.getId()).isEqualTo(1L);
        assertThat(existingEntity.getActive()).isTrue();
        assertThat(existingEntity.getParent()).isNotNull();
        assertThat(existingEntity.getParent().getId()).isEqualTo(10L);
        assertThat(existingEntity.getGroups()).hasSize(1);
    }

    @Test
    void updateEntityFromDtoWithNotFullData() {
        StudentUpdateTo dto = StudentUpdateTo.builder()
                .firstName("Part")
                .birthDate(LocalDate.of(2013, 3, 3))
                .isChild(true)
                .build();

        Student existingEntity = Student.builder()
                .id(1L)
                .firstName("Original")
                .lastName("Student")
                .birthDate(LocalDate.of(2010, 5, 15))
                .email("original@gmail.com")
                .phone("+1111111111")
                .isChild(false)
                .active(true)
                .parent(Parent.builder().id(10L).build())
                .build();

        studentMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getFirstName()).isEqualTo("Part");
        assertThat(existingEntity.getBirthDate()).isEqualTo(LocalDate.of(2013, 3, 3));
        assertThat(existingEntity.getIsChild()).isTrue();
        assertThat(existingEntity.getLastName()).isEqualTo("Student");
        assertThat(existingEntity.getEmail()).isEqualTo("original@gmail.com");
        assertThat(existingEntity.getPhone()).isEqualTo("+1111111111");
        assertThat(existingEntity.getActive()).isTrue();
        assertThat(existingEntity.getParent()).isNotNull();
    }

    @Test
    void updateEntityFromDtoWithNullDto() {
        Student existingEntity = Student.builder()
                .id(1L)
                .firstName("Test")
                .lastName("Student")
                .birthDate(LocalDate.of(2010, 1, 1))
                .email("test@gmail.com")
                .phone("+1234567890")
                .isChild(true)
                .active(true)
                .build();

        studentMapper.updateEntityFromDto(null, existingEntity);

        assertThat(existingEntity.getFirstName()).isEqualTo("Test");
        assertThat(existingEntity.getLastName()).isEqualTo("Student");
        assertThat(existingEntity.getBirthDate()).isEqualTo(LocalDate.of(2010, 1, 1));
        assertThat(existingEntity.getEmail()).isEqualTo("test@gmail.com");
        assertThat(existingEntity.getPhone()).isEqualTo("+1234567890");
        assertThat(existingEntity.getIsChild()).isTrue();
        assertThat(existingEntity.getActive()).isTrue();
    }

    @Test
    void updateEntityFromDtoWithEmptyFields() {
        StudentUpdateTo dto = StudentUpdateTo.builder()
                .firstName("")
                .lastName("")
                .birthDate(LocalDate.of(2010, 1, 1))
                .email("")
                .phone("")
                .isChild(false)
                .build();

        Student existingEntity = Student.builder()
                .id(1L)
                .firstName("Original")
                .lastName("Student")
                .birthDate(LocalDate.of(2010, 5, 15))
                .email("original@email.com")
                .phone("+1111111111")
                .isChild(true)
                .active(true)
                .build();

        studentMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getFirstName()).isEmpty();
        assertThat(existingEntity.getLastName()).isEmpty();
        assertThat(existingEntity.getEmail()).isEmpty();
        assertThat(existingEntity.getPhone()).isEmpty();
        assertThat(existingEntity.getIsChild()).isFalse();
    }
}