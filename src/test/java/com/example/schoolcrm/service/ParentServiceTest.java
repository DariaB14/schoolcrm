package com.example.schoolcrm.service;

import com.example.schoolcrm.dto.readDTO.ParentReadTo;
import com.example.schoolcrm.dto.updateDTO.ParentUpdateTo;
import com.example.schoolcrm.entity.Parent;
import com.example.schoolcrm.entity.Student;
import com.example.schoolcrm.exception.BusinessException;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.mapper.ParentMapper;
import com.example.schoolcrm.repositories.ParentRepository;
import com.example.schoolcrm.repositories.StudentRepository;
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

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ParentServiceTest {

    @Mock
    private ParentRepository parentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ParentMapper parentMapper;

    @Mock
    private SecurityService securityService;

    @InjectMocks
    private ParentService parentService;

    private Parent parent;
    private ParentReadTo parentReadTo;
    private ParentUpdateTo parentUpdateTo;

    @BeforeEach
    void setUp(){
        parent=Parent.builder()
                .id(1L)
                .firstName("Maria")
                .lastName("Green")
                .email("maria@gmail.com")
                .phone("+1234567890")
                .students(Collections.emptyList())
                .build();

        parentReadTo=ParentReadTo.builder()
                .firstName("Maria")
                .lastName("Green")
                .email("maria@gmail.com")
                .phone("+1234567890")
                .children(Collections.emptyList())
                .build();
        parentReadTo.setId(1L);

        parentUpdateTo=ParentUpdateTo.builder()
                .firstName("Maria")
                .lastName("Green")
                .email("maria_new@gmail.com")
                .phone("+1234567890")
                .build();
        parentUpdateTo.setId(1L);
    }

    @Test
    void findAllParents(){
        Pageable pageable = PageRequest.of(0, 10);
        Page<Parent> parentPage = new PageImpl<>(List.of(parent));

        when(securityService.isManager()).thenReturn(true);
        when(parentRepository.findAll(pageable)).thenReturn(parentPage);
        when(parentMapper.toDto(parent)).thenReturn(parentReadTo);

        Page<ParentReadTo> result = parentService.findAll(0, 10);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(parentRepository).findAll(pageable);
    }

    @Test
    void findParentById(){
        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));
        when(parentMapper.toDto(parent)).thenReturn(parentReadTo);

        ParentReadTo result=parentService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFirstName()).isEqualTo("Maria");
    }

    @Test
    void findByIdWhenParentNotFound(){
        when(parentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> parentService.findById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Parent not found with id: 1");
    }

    @Test
    void createParent(){
        when(parentMapper.toEntity(parentUpdateTo)).thenReturn(parent);
        when(parentRepository.save(parent)).thenReturn(parent);
        when(parentMapper.toDto(parent)).thenReturn(parentReadTo);

        ParentReadTo result = parentService.create(parentUpdateTo);

        assertThat(result).isNotNull();
        verify(parentRepository).save(parent);
    }

    @Test
    void updateParent(){
        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));
        when(parentRepository.save(parent)).thenReturn(parent);
        when(parentMapper.toDto(parent)).thenReturn(parentReadTo);

        ParentReadTo result = parentService.update(1L, parentUpdateTo);

        assertThat(result).isNotNull();
        verify(parentMapper).updateEntityFromDto(parentUpdateTo, parent);
    }

    @Test
    void updateWhenParentNotFound(){
        when(parentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> parentService.update(1L, parentUpdateTo))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Parent not found with id: 1");

        verify(parentRepository).findById(1L);
        verify(parentMapper, never()).updateEntityFromDto(any(), any());
        verify(parentRepository, never()).save(any());
    }

    @Test
    void deleteParent(){
        parent.setStudents(Collections.emptyList());
        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));

        parentService.delete(1L);

        verify(parentRepository).findById(1L);
        verify(parentRepository).delete(parent);
    }

    @Test
    void deleteWhenParentNotFound(){
        when(parentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> parentService.delete(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Parent not found with id: 1");

        verify(parentRepository).findById(1L);
        verify(parentRepository, never()).delete(any());

    }

    @Test
    void deleteWhenParentHasStudent(){
        Student student=Student.builder().id(1L).build();
        parent.setStudents(List.of(student));

        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));

        assertThatThrownBy(() -> parentService.delete(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Cannot delete parent with associated students");

        verify(parentRepository).findById(1L);
        verify(parentRepository, never()).delete(any());
    }

    @Test
    void findParentByStudentId(){
        Student student = Student.builder()
                .id(1L)
                .firstName("Student")
                .lastName("Test")
                .parent(parent)
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(parentMapper.toDto(parent)).thenReturn(parentReadTo);

        ParentReadTo result = parentService.findByStudentId(1L);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(parentReadTo);

        verify(studentRepository).findById(1L);
        verify(parentMapper).toDto(parent);
    }

    @Test
    void findParentWhenStudentNotFound(){
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> parentService.findByStudentId(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Student not found with id: 1");

        verify(studentRepository).findById(1L);
        verify(parentMapper, never()).toDto(any());
    }

    @Test
    void findParentWhenStudentDoesNotHaveParent(){
        Student student = Student.builder()
                .id(1L)
                .firstName("Student")
                .lastName("One")
                .parent(null)
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        assertThatThrownBy(() -> parentService.findByStudentId(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Parent not found for student with id: 1");

        verify(studentRepository).findById(1L);
        verify(parentMapper, never()).toDto(any());

    }

    @Test
    void addChildrenToParent(){
        Student student = Student.builder()
                .id(1L)
                .firstName("Student")
                .lastName("Test")
                .parent(null)
                .isChild(false)
                .build();

        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        parentService.addChildToParent(1L, 1L);

        assertThat(student.getParent()).isEqualTo(parent);
        assertThat(student.getIsChild()).isTrue();

        verify(parentRepository).findById(1L);
        verify(studentRepository).findById(1L);
        verify(studentRepository).save(student);
    }

    @Test
    void addChildrenToParentWhenParentNotFound(){
        when(parentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> parentService.addChildToParent(1L, 1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Parent not found with id: 1");

        verify(parentRepository).findById(1L);
        verify(studentRepository, never()).findById(any());
    }

    @Test
    void addChildrenToParentWhenStudentNotFound(){
        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> parentService.addChildToParent(1L, 1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Student not found with id: 1");

        verify(parentRepository).findById(1L);
        verify(studentRepository).findById(1L);
        verify(studentRepository, never()).save(any());
    }

    @Test
    void addChildrenToParentWhenStudentHaveParent(){Parent existingParent = Parent.builder().id(2L).build();
        Student student = Student.builder()
                .id(1L)
                .firstName("Student")
                .lastName("One")
                .parent(existingParent)
                .isChild(true)
                .build();

        when(parentRepository.findById(1L)).thenReturn(Optional.of(parent));
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        assertThatThrownBy(() -> parentService.addChildToParent(1L, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Student already has a parent");

        verify(parentRepository).findById(1L);
        verify(studentRepository).findById(1L);
        verify(studentRepository, never()).save(any());

    }
}