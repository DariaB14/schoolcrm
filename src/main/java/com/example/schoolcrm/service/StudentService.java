package com.example.schoolcrm.service;

import com.example.schoolcrm.dto.readDTO.StudentReadTo;
import com.example.schoolcrm.dto.updateDTO.StudentUpdateTo;
import com.example.schoolcrm.entity.Parent;
import com.example.schoolcrm.entity.Student;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.repositories.ParentRepository;
import com.example.schoolcrm.repositories.StudentRepository;
import com.example.schoolcrm.mapper.StudentMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentService {
    private final StudentRepository studentRepository;
    private final ParentRepository parentRepository;
    private final StudentMapper studentMapper;

    public StudentService(StudentRepository studentRepository, ParentRepository parentRepository,
                          StudentMapper studentMapper) {
        this.studentRepository = studentRepository;
        this.parentRepository = parentRepository;
        this.studentMapper = studentMapper;
    }

    @Transactional(readOnly = true)
    public Page<StudentReadTo> findAll(int page, int size) {
        Pageable pageable= PageRequest.of(page, size);
        Page<Student> students;
        students=studentRepository.findAll(pageable);
        return students.map(studentMapper::toDto);
    }

    @Transactional(readOnly = true)
    public StudentReadTo findById(Long id) {
        return studentRepository.findById(id)
                .map(studentMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + id));
    }

    public StudentReadTo create(StudentUpdateTo studentTo) {
        Student student = studentMapper.toEntity(studentTo);

        if (studentTo.getParentId() != null) {
            Parent parent = parentRepository.findById(studentTo.getParentId())
                    .orElseThrow(() -> new EntityNotFoundException("Parent not found with id: " + studentTo.getParentId()));
            student.setParent(parent);
        }

        Student saved = studentRepository.save(student);
        return studentMapper.toDto(saved);
    }

    public StudentReadTo update(Long id, StudentUpdateTo studentTo) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + id));

        studentMapper.updateEntityFromDto(studentTo, existing);

        if (studentTo.getParentId() != null) {
            Parent parent = parentRepository.findById(studentTo.getParentId())
                    .orElseThrow(() -> new EntityNotFoundException("Parent not found with id: " + studentTo.getParentId()));
            existing.setParent(parent);
        }

        Student updated = studentRepository.save(existing);
        return studentMapper.toDto(updated);
    }

    public void delete(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + id));
        studentRepository.delete(student);
    }

    @Transactional(readOnly = true)
    public List<StudentReadTo> findByGroupId(Long groupId) {
        return studentMapper.toDtoList(studentRepository.findByGroups_Id(groupId));
    }
}
