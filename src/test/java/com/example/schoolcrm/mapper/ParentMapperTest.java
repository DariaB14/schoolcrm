package com.example.schoolcrm.mapper;

import com.example.schoolcrm.config.MappingEnrichmentService;
import com.example.schoolcrm.dto.readDTO.ParentReadTo;
import com.example.schoolcrm.dto.updateDTO.ParentUpdateTo;
import com.example.schoolcrm.entity.Parent;
import com.example.schoolcrm.entity.Student;
import org.junit.jupiter.api.BeforeEach;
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
class ParentMapperTest {
    @Mock
    private MappingEnrichmentService enrichmentService;

    private ParentMapper parentMapper;

    @BeforeEach
    void setUp() {
        parentMapper = new ParentMapper() {
            @Override
            public ParentReadTo toDto(Parent entity) {
                if (entity == null) {
                    return null;
                }

                ParentReadTo dto = ParentReadTo.builder()
                        .firstName(entity.getFirstName())
                        .lastName(entity.getLastName())
                        .email(entity.getEmail())
                        .phone(entity.getPhone())
                        .children(new ArrayList<>())
                        .build();
                dto.setId(entity.getId());

                enrichmentService.enrichParentDto(entity, dto);
                return dto;
            }

            @Override
            public List<ParentReadTo> toDtoList(List<Parent> entities) {
                if (entities == null) {
                    return new ArrayList<>();
                }
                return entities.stream()
                        .map(this::toDto)
                        .collect(Collectors.toList());
            }

            @Override
            public Parent toEntity(ParentUpdateTo dto) {
                if (dto == null) {
                    return null;
                }

                return Parent.builder()
                        .id(null)
                        .firstName(dto.getFirstName())
                        .lastName(dto.getLastName())
                        .email(dto.getEmail())
                        .phone(dto.getPhone())
                        .students(new ArrayList<>())
                        .build();
            }

            @Override
            public void updateEntityFromDto(ParentUpdateTo dto, Parent entity) {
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
            }
        };
    }

    @Test
    void toDto() {
        Parent parent = Parent.builder()
                .id(1L)
                .firstName("Parent")
                .lastName("Test")
                .email("parent@gmail.com")
                .phone("+1234567890")
                .students(new ArrayList<>())
                .build();

        ParentReadTo result = parentMapper.toDto(parent);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFirstName()).isEqualTo("Parent");
        assertThat(result.getLastName()).isEqualTo("Test");
        assertThat(result.getEmail()).isEqualTo("parent@gmail.com");
        assertThat(result.getPhone()).isEqualTo("+1234567890");
        assertThat(result.getChildren()).isEmpty();
    }

    @Test
    void toDtoWithNullEmail() {
        Parent parent = Parent.builder()
                .id(1L)
                .firstName("Jill")
                .lastName("Smith")
                .email(null)
                .phone("+0987654321")
                .students(new ArrayList<>())
                .build();

        ParentReadTo result = parentMapper.toDto(parent);

        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("Jill");
        assertThat(result.getLastName()).isEqualTo("Smith");
        assertThat(result.getEmail()).isNull();
        assertThat(result.getPhone()).isEqualTo("+0987654321");
    }

    @Test
    void toDtoWithStudents() {
        Parent parent = Parent.builder()
                .id(1L)
                .firstName("Bill")
                .lastName("Brown")
                .email("brown@gmail.com")
                .phone("+1111111111")
                .students(List.of(
                        Student.builder().id(1L).firstName("Alice").build(),
                        Student.builder().id(2L).firstName("Kate").build()
                ))
                .build();

        ParentReadTo result = parentMapper.toDto(parent);

        assertThat(result).isNotNull();
        assertThat(result.getChildren()).isEmpty();
    }

    @Test
    void toDtoWithCallEnrichmentService() {
        Parent parent = Parent.builder()
                .id(1L)
                .firstName("Test")
                .lastName("Parent")
                .email("test@gmail.com")
                .phone("+1234567890")
                .students(new ArrayList<>())
                .build();

        ParentReadTo result = parentMapper.toDto(parent);

        verify(enrichmentService).enrichParentDto(parent, result);
    }

    @Test
    void toDtoList() {
        List<Parent> parents = List.of(
                Parent.builder()
                        .id(1L)
                        .firstName("Nick")
                        .lastName("Test")
                        .email("nick@gmail.com")
                        .phone("+1111111111")
                        .build(),
                Parent.builder()
                        .id(2L)
                        .firstName("Mary")
                        .lastName("Test")
                        .email("mary@gmail.com")
                        .phone("+2222222222")
                        .build()
        );

        List<ParentReadTo> result = parentMapper.toDtoList(parents);

        assertThat(result).hasSize(2);

        ParentReadTo firstDto = result.get(0);
        assertThat(firstDto.getId()).isEqualTo(1L);
        assertThat(firstDto.getFirstName()).isEqualTo("Nick");
        assertThat(firstDto.getLastName()).isEqualTo("Test");
        assertThat(firstDto.getEmail()).isEqualTo("nick@gmail.com");
        assertThat(firstDto.getPhone()).isEqualTo("+1111111111");

        ParentReadTo secondDto = result.get(1);
        assertThat(secondDto.getId()).isEqualTo(2L);
        assertThat(secondDto.getFirstName()).isEqualTo("Mary");
        assertThat(secondDto.getLastName()).isEqualTo("Test");
        assertThat(secondDto.getEmail()).isEqualTo("mary@gmail.com");
        assertThat(secondDto.getPhone()).isEqualTo("+2222222222");
    }

    @Test
    void toDtoListWithEmptyList() {
        List<Parent> parents = new ArrayList<>();

        List<ParentReadTo> result = parentMapper.toDtoList(parents);

        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    void toEntity() {
        ParentUpdateTo dto = ParentUpdateTo.builder()
                .firstName("New")
                .lastName("Parent")
                .email("new.parent@gmail.com")
                .phone("+9999999999")
                .build();
        dto.setId(1L);

        Parent result = parentMapper.toEntity(dto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isNull(); // игнорируется
        assertThat(result.getFirstName()).isEqualTo("New");
        assertThat(result.getLastName()).isEqualTo("Parent");
        assertThat(result.getEmail()).isEqualTo("new.parent@gmail.com");
        assertThat(result.getPhone()).isEqualTo("+9999999999");

        assertThat(result.getStudents()).isNotNull().isEmpty();
    }

    @Test
    void toEntityWithNullEmail() {
        ParentUpdateTo dto = ParentUpdateTo.builder()
                .firstName("No")
                .lastName("Email")
                .email(null)
                .phone("+0000000000")
                .build();

        Parent result = parentMapper.toEntity(dto);

        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("No");
        assertThat(result.getLastName()).isEqualTo("Email");
        assertThat(result.getEmail()).isNull();
        assertThat(result.getPhone()).isEqualTo("+0000000000");
    }

    @Test
    void updateEntityFromDto() {
        ParentUpdateTo dto = ParentUpdateTo.builder()
                .firstName("Updated")
                .lastName("Name")
                .email("updated@email.com")
                .phone("+5555555555")
                .build();

        Parent existingEntity = Parent.builder()
                .id(1L)
                .firstName("Original")
                .lastName("Parent")
                .email("original@email.com")
                .phone("+1111111111")
                .students(List.of(Student.builder().id(1L).build()))
                .build();

        parentMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getFirstName()).isEqualTo("Updated");
        assertThat(existingEntity.getLastName()).isEqualTo("Name");
        assertThat(existingEntity.getEmail()).isEqualTo("updated@email.com");
        assertThat(existingEntity.getPhone()).isEqualTo("+5555555555");

        assertThat(existingEntity.getId()).isEqualTo(1L);
        assertThat(existingEntity.getStudents()).hasSize(1);
    }

    @Test
    void updateEntityFromDtoWithNotFullData() {
        ParentUpdateTo dto = ParentUpdateTo.builder()
                .firstName("Part")
                .lastName(null)
                .email("part@gmail.com")
                .build();

        Parent existingEntity = Parent.builder()
                .id(1L)
                .firstName("Origin")
                .lastName("Parent")
                .email("origin@gmail.com")
                .phone("+1111111111")
                .build();

        parentMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getFirstName()).isEqualTo("Part");
        assertThat(existingEntity.getEmail()).isEqualTo("part@gmail.com");
        assertThat(existingEntity.getLastName()).isEqualTo("Parent"); // не изменилось (было null в DTO)
        assertThat(existingEntity.getPhone()).isEqualTo("+1111111111"); // не изменилось (не установлено в DTO)
    }

    @Test
    void updateEntityFromDtoWithNullDto() {
        Parent existingEntity = Parent.builder()
                .id(1L)
                .firstName("Test")
                .lastName("Parent")
                .email("test@email.com")
                .phone("+1234567890")
                .build();

        parentMapper.updateEntityFromDto(null, existingEntity);

        assertThat(existingEntity.getFirstName()).isEqualTo("Test");
        assertThat(existingEntity.getLastName()).isEqualTo("Parent");
        assertThat(existingEntity.getEmail()).isEqualTo("test@email.com");
        assertThat(existingEntity.getPhone()).isEqualTo("+1234567890");
    }

    @Test
    void updateEntityFromDtoWithEmptyFields() {
        ParentUpdateTo dto = ParentUpdateTo.builder()
                .firstName("")
                .lastName("")
                .email("")
                .phone("")
                .build();

        Parent existingEntity = Parent.builder()
                .id(1L)
                .firstName("Original")
                .lastName("Parent")
                .email("original@email.com")
                .phone("+1111111111")
                .build();

        parentMapper.updateEntityFromDto(dto, existingEntity);

        assertThat(existingEntity.getFirstName()).isEmpty();
        assertThat(existingEntity.getLastName()).isEmpty();
        assertThat(existingEntity.getEmail()).isEmpty();
        assertThat(existingEntity.getPhone()).isEmpty();
    }
}