package com.example.schoolcrm.service;

import com.example.schoolcrm.dto.readDTO.PaymentReadTo;
import com.example.schoolcrm.dto.readDTO.StudentReadTo;
import com.example.schoolcrm.dto.updateDTO.StudentUpdateTo;
import com.example.schoolcrm.entity.Parent;
import com.example.schoolcrm.entity.Payment;
import com.example.schoolcrm.entity.Student;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.mapper.StudentMapper;
import com.example.schoolcrm.repositories.ParentRepository;
import com.example.schoolcrm.repositories.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ParentRepository parentRepository;

    @Mock
    private StudentMapper studentMapper;

    @InjectMocks
    private StudentService studentService;

    private Student student;
    private StudentReadTo studentReadTo;
    private StudentUpdateTo studentUpdateTo;
    private Parent parent;

    @BeforeEach
    void setUp() {
        parent = Parent.builder()
                .id(1L)
                .firstName("Parent")
                .lastName("Test")
                .build();

        student = Student.builder()
                .id(1L)
                .firstName("Student")
                .lastName("Test")
                .birthDate(LocalDate.of(2010, 1, 1))
                .email("student@gmail.com")
                .phone("1234567890")
                .isChild(true)
                .active(true)
                .parent(parent)
                .groups(new ArrayList<>())
                .build();

        studentReadTo = StudentReadTo.builder()
                .firstName("Student")
                .lastName("Test")
                .birthDate(LocalDate.of(2010, 1, 1))
                .email("student@example.com")
                .phone("1234567890")
                .isChild(true)
                .active(true)
                .parentId(1L)
                .groups(Collections.emptyList())
                .build();
        studentReadTo.setId(1L);

        studentUpdateTo = StudentUpdateTo.builder()
                .firstName("Student")
                .lastName("Test")
                .birthDate(LocalDate.of(2010, 1, 1))
                .email("student@example.com")
                .phone("1234567890")
                .isChild(true)
                .parentId(1L)
                .build();
    }

    @Test
    void findAll(){
        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> paymentPage = new PageImpl<>(List.of(student));

        when(studentRepository.findAll(pageable)).thenReturn(paymentPage);
        when(studentMapper.toDto(student)).thenReturn(studentReadTo);

        Page<StudentReadTo> result=studentService.findAll(0, 10);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(studentReadTo);

        verify(studentRepository).findAll(pageable);
        verify(studentMapper).toDto(student);
    }

    @Test
    void findById(){
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentMapper.toDto(student)).thenReturn(studentReadTo);

        StudentReadTo result=studentService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(studentReadTo);

        verify(studentRepository).findById(1L);
        verify(studentMapper).toDto(student);
    }

    @Test
    void findByIdWhenNotFound(){
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.findById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Student not found with id: 1");

        verify(studentRepository).findById(1L);
    }

    @Test
    void create() {
        when(studentMapper.toEntity(studentUpdateTo)).thenReturn(student);
        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));
        when(studentRepository.save(student)).thenReturn(student);
        when(studentMapper.toDto(student)).thenReturn(studentReadTo);

        StudentReadTo result = studentService.create(studentUpdateTo);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(studentReadTo);

        verify(studentMapper).toEntity(studentUpdateTo);
        verify(parentRepository).findById(1L);
        verify(studentRepository).save(student);
        verify(studentMapper).toDto(student);
    }

    @Test
    void createWithoutParent() {
        StudentUpdateTo student1To = StudentUpdateTo.builder()
                .firstName("Student")
                .lastName("Test")
                .birthDate(LocalDate.of(2000, 1, 1))
                .email("student@example.com")
                .phone("1234567890")
                .isChild(false)
                .parentId(null)
                .build();

        Student student1 = Student.builder()
                .firstName("Student")
                .lastName("Test")
                .birthDate(LocalDate.of(2000, 1, 1))
                .email("student@example.com")
                .phone("1234567890")
                .isChild(false)
                .parent(null)
                .build();

        when(studentMapper.toEntity(student1To)).thenReturn(student1);
        when(studentRepository.save(student1)).thenReturn(student1);
        when(studentMapper.toDto(student1)).thenReturn(studentReadTo);

        StudentReadTo result = studentService.create(student1To);

        assertThat(result).isNotNull();

        verify(studentMapper).toEntity(student1To);
        verify(parentRepository, never()).findById(any());
        verify(studentRepository).save(student1);
    }

    @Test
    void createWhenParentNotFound() {
        when(studentMapper.toEntity(studentUpdateTo)).thenReturn(student);
        when(parentRepository.findById(999L)).thenReturn(Optional.empty());

        studentUpdateTo.setParentId(999L);

        assertThatThrownBy(() -> studentService.create(studentUpdateTo))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Parent not found with id: 999");

        verify(studentRepository, never()).save(any());
    }

    @Test
    void update() {
        StudentUpdateTo updateTo = StudentUpdateTo.builder()
                .firstName("StudentNew")
                .lastName("Test")
                .birthDate(LocalDate.of(2015, 2, 2))
                .email("student_new@example.com")
                .phone("0987654321")
                .isChild(false)
                .parentId(1L)
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));
        when(studentRepository.save(student)).thenReturn(student);
        when(studentMapper.toDto(student)).thenReturn(studentReadTo);

        StudentReadTo result = studentService.update(1L, updateTo);

        assertThat(result).isNotNull();

        verify(studentRepository).findById(1L);
        verify(studentMapper).updateEntityFromDto(updateTo, student);
        verify(parentRepository).findById(1L);
        verify(studentRepository).save(student);
    }

    @Test
    void updateWhenStudentNotFound() {
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.update(999L, studentUpdateTo))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Student not found with id: 999");

        verify(studentRepository, never()).save(any());
    }

    @Test
    void updateWhenParentNotFound() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(parentRepository.findById(999L)).thenReturn(Optional.empty());

        studentUpdateTo.setParentId(999L);

        assertThatThrownBy(() -> studentService.update(1L, studentUpdateTo))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Parent not found with id: 999");

        verify(studentRepository, never()).save(any());
    }

    @Test
    void delete() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        studentService.delete(1L);

        verify(studentRepository).findById(1L);
        verify(studentRepository).delete(student);
    }

    @Test
    void deleteWhenStudentNotFound() {
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.delete(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Student not found with id: 999");

        verify(studentRepository, never()).delete(any());
    }

    @Test
    void findByGroupId() {
        List<Student> students = List.of(student);
        List<StudentReadTo> studentReadTos = List.of(studentReadTo);

        when(studentRepository.findByGroups_Id(1L)).thenReturn(students);
        when(studentMapper.toDtoList(students)).thenReturn(studentReadTos);

        List<StudentReadTo> result = studentService.findByGroupId(1L);

        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(studentReadTo);

        verify(studentRepository).findByGroups_Id(1L);
        verify(studentMapper).toDtoList(students);
    }

    @Test
    void findByGroupIdWhenNoStudents() {
        when(studentRepository.findByGroups_Id(1L)).thenReturn(Collections.emptyList());
        when(studentMapper.toDtoList(Collections.emptyList())).thenReturn(Collections.emptyList());

        List<StudentReadTo> result = studentService.findByGroupId(1L);

        assertThat(result).isNotNull();
        assertThat(result).isEmpty();

        verify(studentRepository).findByGroups_Id(1L);
        verify(studentMapper).toDtoList(Collections.emptyList());
    }
}
