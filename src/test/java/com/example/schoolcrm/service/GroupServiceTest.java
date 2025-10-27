package com.example.schoolcrm.service;

import com.example.schoolcrm.dto.info.StudentInfoTo;
import com.example.schoolcrm.dto.info.TeacherInfoTo;
import com.example.schoolcrm.dto.readDTO.GroupReadTo;
import com.example.schoolcrm.dto.updateDTO.GroupUpdateTo;
import com.example.schoolcrm.entity.Course;
import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Student;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.enums.Language;
import com.example.schoolcrm.exception.AccessDeniedException;
import com.example.schoolcrm.exception.BusinessException;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.mapper.GroupMapper;
import com.example.schoolcrm.repositories.GroupRepository;
import com.example.schoolcrm.repositories.StudentRepository;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GroupServiceTest {
    @Mock
    private GroupRepository groupRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private SecurityService securityService;

    @Mock
    private GroupMapper groupMapper;

    @InjectMocks
    private GroupService groupService;

    private Teacher teacher;
    private Student student;
    private Group group;
    private Course course;
    private GroupReadTo groupReadTo;
    private GroupUpdateTo groupUpdateTo;
    private TeacherInfoTo teacherInfoTo;
    private StudentInfoTo studentInfoTo;

    @BeforeEach
    void setUp() {
        teacher = Teacher.builder()
                .id(1L)
                .firstName("John")
                .lastName("Brown")
                .email("john.test@mail.ru")
                .build();

        student = Student.builder()
                .id(1L)
                .firstName("Nick")
                .lastName("Smith")
                .email("nick14@gmail.com")
                .build();

        group = Group.builder()
                .id(1L)
                .name("Easy English")
                .language(Language.ENGLISH)
                .teacher(teacher)
                .students(new ArrayList<>())
                .schedule(new ArrayList<>())
                .active(true)
                .course(course)
                .build();

        teacherInfoTo = TeacherInfoTo.builder()
                .id(1L)
                .firstName("John")
                .lastName("Brown")
                .build();

        studentInfoTo = StudentInfoTo.builder()
                .id(1L)
                .firstName("Nick")
                .lastName("Smith")
                .build();

        groupReadTo = GroupReadTo.builder()
                .name("Easy English")
                .language(Language.ENGLISH)
                .teacherId(1L)
                .teacher(teacherInfoTo)
                .active(true)
                .schedule(Collections.emptyList())
                .students(List.of(studentInfoTo))
                .build();
        groupReadTo.setId(1L);

        groupUpdateTo = GroupUpdateTo.builder()
                .name("Easy English for Adult")
                .language(Language.ENGLISH)
                .teacherId(1L)
                .build();
    }

    @Test
    void findAllGroups() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Group> groupPage = new PageImpl<>(List.of(group));

        when(securityService.isManager()).thenReturn(true);
        when(groupRepository.findAll(pageable)).thenReturn(groupPage);
        when(groupMapper.toDto(group)).thenReturn(groupReadTo);

        Page<GroupReadTo> result = groupService.findAll(0, 10);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(groupRepository).findAll(pageable);
        verify(securityService, never()).isTeacher();
    }

    @Test
    void findAllGroupsByTeacher() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Group> groupPage = new PageImpl<>(List.of(group));

        when(securityService.isManager()).thenReturn(false);
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentTeacher()).thenReturn(teacher);
        when(groupRepository.findByTeacher(teacher, pageable)).thenReturn(groupPage);
        when(groupMapper.toDto(group)).thenReturn(groupReadTo);

        Page<GroupReadTo> result = groupService.findAll(0, 10);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(groupRepository).findByTeacher(teacher, pageable);
        verify(groupRepository, never()).findAll(pageable);
    }

    @Test
    void findAllGroupsWithoutAccess() {
        Pageable pageable = PageRequest.of(0, 10);

        when(securityService.isManager()).thenReturn(false);
        when(securityService.isTeacher()).thenReturn(false);

        Page<GroupReadTo> result = groupService.findAll(0, 10);

        assertThat(result).isEmpty();
        verify(groupRepository, never()).findAll(any(Pageable.class));
        verify(groupRepository, never()).findByTeacher(any(Teacher.class), any(Pageable.class));
    }

    @Test
    void findById() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(securityService.isManager()).thenReturn(true);
        when(groupMapper.toDto(group)).thenReturn(groupReadTo);

        GroupReadTo result = groupService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void findByIdGroupByTeacher() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(securityService.isManager()).thenReturn(false);
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentTeacher()).thenReturn(teacher);
        when(groupMapper.toDto(group)).thenReturn(groupReadTo);

        GroupReadTo result = groupService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void findByIdWithoutAccess() {
        Teacher differentTeacher = Teacher.builder().id(2L).build();
        group.setTeacher(differentTeacher);

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(securityService.isManager()).thenReturn(false);
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentTeacher()).thenReturn(teacher);

        assertThatThrownBy(() -> groupService.findById(1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Access denied to this group");
    }

    @Test
    void findByIdWhenGroupNotFound() {
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.findById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Group not found with id: 1");
    }

    @Test
    void createGroupByManager() {
        when(securityService.isManager()).thenReturn(true);
        when(groupMapper.toEntity(groupUpdateTo)).thenReturn(group);
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(groupRepository.save(group)).thenReturn(group);
        when(groupMapper.toDto(group)).thenReturn(groupReadTo);

        GroupReadTo result = groupService.create(groupUpdateTo);

        assertThat(result).isNotNull();
        verify(groupRepository).save(group);
        assertThat(group.getTeacher()).isEqualTo(teacher);
    }

    @Test
    void createGroupByNotManager() {
        when(securityService.isManager()).thenReturn(false);

        assertThatThrownBy(() -> groupService.create(groupUpdateTo))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Only managers can create groups");
    }

    @Test
    void createGroupWhenTeacherNotFound() {
        when(securityService.isManager()).thenReturn(true);
        when(groupMapper.toEntity(groupUpdateTo)).thenReturn(group);
        when(teacherRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.create(groupUpdateTo))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Teacher not found with id: 1");
    }

    @Test
    void addStudentToGroup() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(securityService.isManager()).thenReturn(true);

        groupService.addStudentToGroup(1L, 1L);

        assertThat(group.getStudents()).contains(student);
        verify(groupRepository).save(group);
    }

    @Test
    void addStudentToGroupWhenStudentIsInGroup() {
        group.getStudents().add(student);

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(securityService.isManager()).thenReturn(true);

        assertThatThrownBy(() -> groupService.addStudentToGroup(1L, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Student already in group");
    }

    @Test
    void addStudentToGroupWhenGroupNotFound() {
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.addStudentToGroup(1L, 1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Group not found with id: 1");
    }

    @Test
    void addStudentToGroupWhenStudentNotFound() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.addStudentToGroup(1L, 1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Student not found with id: 1");
    }

    @Test
    void removeStudentFromGroup() {
        group.getStudents().add(student);
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(securityService.isManager()).thenReturn(true);

        groupService.removeStudentFromGroup(1L, 1L);

        assertThat(group.getStudents()).doesNotContain(student);
        verify(groupRepository).save(group);
    }

    @Test
    void removeStudentFromGroupWhenStudentIsNotInGroup() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(securityService.isManager()).thenReturn(true);

        assertThatThrownBy(() -> groupService.removeStudentFromGroup(1L, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Student is not in this group");
    }
}