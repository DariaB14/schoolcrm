package com.example.schoolcrm.service;

import com.example.schoolcrm.dto.readDTO.ParentReadTo;
import com.example.schoolcrm.dto.updateDTO.ParentUpdateTo;
import com.example.schoolcrm.entity.Parent;
import com.example.schoolcrm.entity.Student;
import com.example.schoolcrm.exception.BusinessException;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.repositories.ParentRepository;
import com.example.schoolcrm.repositories.StudentRepository;
import com.example.schoolcrm.mapper.ParentMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ParentService {
    private final ParentRepository parentRepository;
    private final StudentRepository studentRepository;
    private final ParentMapper parentMapper;

    public ParentService(ParentRepository parentRepository, StudentRepository studentRepository,
                         ParentMapper parentMapper) {
        this.parentRepository = parentRepository;
        this.studentRepository = studentRepository;
        this.parentMapper = parentMapper;
    }

    @Transactional(readOnly = true)
    public Page<ParentReadTo> findAll(int page, int size) {
        Pageable pageable= PageRequest.of(page, size);
        Page<Parent> parents=parentRepository.findAll(pageable);
        return parents.map(parentMapper::toDto);
    }

    @Transactional(readOnly = true)
    public ParentReadTo findById(Long id) {
        return parentRepository.findById(id)
                .map(parentMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Parent not found with id: " + id));
    }

    public ParentReadTo create(ParentUpdateTo parentTo) {
        Parent parent = parentMapper.toEntity(parentTo);
        Parent saved = parentRepository.save(parent);
        return parentMapper.toDto(saved);
    }

    public ParentReadTo update(Long id, ParentUpdateTo parentTo) {
        Parent existing = parentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Parent not found with id: " + id));

        parentMapper.updateEntityFromDto(parentTo, existing);
        Parent updated = parentRepository.save(existing);
        return parentMapper.toDto(updated);
    }

    public void delete(Long id) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Parent not found with id: " + id));

        if (!parent.getStudents().isEmpty()) {
            throw new BusinessException("Cannot delete parent with associated students");
        }

        parentRepository.delete(parent);
    }

    @Transactional(readOnly = true)
    public ParentReadTo findByStudentId(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));

        if (student.getParent() == null) {
            throw new EntityNotFoundException("Parent not found for student with id: " + studentId);
        }

        return parentMapper.toDto(student.getParent());
    }

    public void addChildToParent(Long parentId, Long studentId) {
        Parent parent = parentRepository.findById(parentId)
                .orElseThrow(() -> new EntityNotFoundException("Parent not found with id: " + parentId));
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));

        if (student.getParent() != null) {
            throw new BusinessException("Student already has a parent");
        }

        student.setParent(parent);
        student.setIsChild(true);
        studentRepository.save(student);
    }
}
