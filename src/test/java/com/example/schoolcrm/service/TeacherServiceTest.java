package com.example.schoolcrm.service;

import com.example.schoolcrm.dto.readDTO.TeacherReadTo;
import com.example.schoolcrm.dto.updateDTO.TeacherUpdateTo;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.enums.Language;
import com.example.schoolcrm.exception.AccessDeniedException;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.mapper.TeacherMapper;
import com.example.schoolcrm.repositories.TeacherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TeacherServiceTest {

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private TeacherMapper teacherMapper;

    @Mock
    private SecurityService securityService;

    @InjectMocks
    private TeacherService teacherService;

    private Teacher teacher;
    private TeacherReadTo teacherReadTo;
    private TeacherUpdateTo teacherUpdateTo;

    @BeforeEach
    void setUp() {
        teacher = Teacher.builder()
                .id(1L)
                .firstName("Nick")
                .lastName("Brown")
                .email("nick_teacher@gmail.com")
                .phone("+1234567890")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("50.00"))
                .active(true)
                .build();

        teacherReadTo = TeacherReadTo.builder()
                .firstName("Nick")
                .lastName("Brown")
                .email("nick_teacher@gmail.com")
                .phone("+1234567890")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("50.00"))
                .active(true)
                .groups(Collections.emptyList())
                .build();
        teacherReadTo.setId(1L);

        teacherUpdateTo = TeacherUpdateTo.builder()
                .firstName("Nick")
                .lastName("Brown")
                .email("nick_new@gmail.com")
                .phone("+1234567890")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("55.00"))
                .build();
        teacherUpdateTo.setId(1L);
    }

    @Test
    void findAll_WhenManager_ShouldReturnPageOfTeachers() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Teacher> teacherPage = new PageImpl<>(List.of(teacher));

        when(securityService.isManager()).thenReturn(true);
        when(teacherRepository.findAll(pageable)).thenReturn(teacherPage);
        when(teacherMapper.toDto(teacher)).thenReturn(teacherReadTo);

        Page<TeacherReadTo> result = teacherService.findAll(0, 10);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(teacherRepository).findAll(pageable);
    }

    @Test
    void findAll_WhenNotManager_ShouldThrowAccessDeniedException() {
        when(securityService.isManager()).thenReturn(false);

        assertThatThrownBy(() -> teacherService.findAll(0, 10))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Only managers can view all teachers");
    }

    @Test
    void findById_WhenTeacherExistsAndManager_ShouldReturnTeacher() {
        when(securityService.isManager()).thenReturn(true);
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(teacherMapper.toDto(teacher)).thenReturn(teacherReadTo);

        TeacherReadTo result = teacherService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFirstName()).isEqualTo("Nick");
    }

    @Test
    void findById_WhenTeacherExistsAndSameTeacher_ShouldReturnTeacher() {
        // Given
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentUserEmail()).thenReturn("nick_teacher@gmail.com");
        when(teacherRepository.findByEmail("nick_teacher@gmail.com")).thenReturn(Optional.of(teacher));
        when(teacherMapper.toDto(teacher)).thenReturn(teacherReadTo);

        // When
        TeacherReadTo result = teacherService.findById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void findById_WhenTeacherExistsButDifferentTeacher_ShouldThrowAccessDeniedException() {
        Teacher differentTeacher = Teacher.builder().id(2L).email("other_teacher@gmail.com").build();

        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentUserEmail()).thenReturn("other_teacher@gmail.com");
        when(teacherRepository.findByEmail("other_teacher@gmail.com")).thenReturn(Optional.of(differentTeacher));

        assertThatThrownBy(() -> teacherService.findById(1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("You can only view your own profile");
    }

    @Test
    void findById_WhenTeacherNotFound_ShouldThrowEntityNotFoundException() {
        when(teacherRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teacherService.findById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Teacher not found with id: 1");
    }

    @Test
    void create_WhenManager_ShouldCreateTeacher() {
        when(securityService.isManager()).thenReturn(true);
        when(teacherMapper.toEntity(teacherUpdateTo)).thenReturn(teacher);
        when(teacherRepository.save(teacher)).thenReturn(teacher);
        when(teacherMapper.toDto(teacher)).thenReturn(teacherReadTo);

        TeacherReadTo result = teacherService.create(teacherUpdateTo);

        assertThat(result).isNotNull();
        verify(teacherRepository).save(teacher);
        assertThat(teacher.isActive()).isTrue();
    }

    @Test
    void create_WhenNotManager_ShouldThrowAccessDeniedException() {
        when(securityService.isManager()).thenReturn(false);

        assertThatThrownBy(() -> teacherService.create(teacherUpdateTo))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Only managers can create teachers");
    }

    @Test
    void update_WhenManager_ShouldUpdateTeacher() {
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentUserEmail()).thenReturn("nick_teacher@gmail.com");
        when(teacherRepository.findByEmail("nick_teacher@gmail.com")).thenReturn(Optional.of(teacher));
        when(teacherRepository.save(teacher)).thenReturn(teacher);
        when(teacherMapper.toDto(teacher)).thenReturn(teacherReadTo);

        TeacherReadTo result = teacherService.update(1L, teacherUpdateTo);

        assertThat(result).isNotNull();
        verify(teacherMapper).updateEntityFromDto(teacherUpdateTo, teacher);
    }

    @Test
    void update_WhenSameTeacher_ShouldUpdateTeacher() {
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentUserEmail()).thenReturn("john.doe@example.com");
        when(teacherRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(teacher));
        when(teacherRepository.save(teacher)).thenReturn(teacher);
        when(teacherMapper.toDto(teacher)).thenReturn(teacherReadTo);

        TeacherReadTo result = teacherService.update(1L, teacherUpdateTo);

        assertThat(result).isNotNull();
        verify(teacherMapper).updateEntityFromDto(teacherUpdateTo, teacher);
    }

    @Test
    void deactivate_WhenManager_ShouldDeactivateTeacher() {
        when(securityService.isManager()).thenReturn(true);
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));

        teacherService.deactivate(1L);

        assertThat(teacher.isActive()).isFalse();
        verify(teacherRepository).save(teacher);
    }

    @Test
    void deactivate_WhenNotManager_ShouldThrowAccessDeniedException() {
        when(securityService.isManager()).thenReturn(false);

        assertThatThrownBy(() -> teacherService.deactivate(1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Only managers can deactivate teachers");
    }

    @Test
    void findByLanguage_ShouldReturnTeachersByLanguage() {
        List<Teacher> teachers = List.of(teacher);
        when(teacherRepository.findByLanguage(Language.ENGLISH)).thenReturn(teachers);
        when(teacherMapper.toDtoList(teachers)).thenReturn(List.of(teacherReadTo));

        List<TeacherReadTo> result = teacherService.findByLanguage(Language.ENGLISH);

        assertThat(result).hasSize(1);
        verify(teacherRepository).findByLanguage(Language.ENGLISH);
    }
}
