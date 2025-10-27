package com.example.schoolcrm.service;

import com.example.schoolcrm.dto.readDTO.TeacherReadTo;
import com.example.schoolcrm.dto.updateDTO.TeacherUpdateTo;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.enums.Language;
import com.example.schoolcrm.exception.AccessDeniedException;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.repositories.TeacherRepository;
import com.example.schoolcrm.mapper.TeacherMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TeacherService {
    private final TeacherRepository teacherRepository;
    private final TeacherMapper teacherMapper;
    private final SecurityService securityService;

    public TeacherService(TeacherRepository teacherRepository, TeacherMapper teacherMapper,
                          SecurityService securityService) {
        this.teacherRepository = teacherRepository;
        this.teacherMapper = teacherMapper;
        this.securityService = securityService;
    }

    @Transactional(readOnly = true)
    public Page<TeacherReadTo> findAll(int page, int size) {
        Pageable pageable=PageRequest.of(page, size);
        Page<Teacher> teachers;
        if (!securityService.isManager()) {
            throw new AccessDeniedException("Only managers can view all teachers");
        }
        teachers=teacherRepository.findAll(pageable);
        return teachers.map(teacherMapper::toDto);
    }

    @Transactional(readOnly = true)
    public TeacherReadTo findById(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + id));

        if (securityService.isTeacher()) {
            Teacher currentTeacher = getCurrentTeacher();
            if (!teacher.getId().equals(currentTeacher.getId())) {
                throw new AccessDeniedException("You can only view your own profile");
            }
        }

        return teacherMapper.toDto(teacher);
    }

    public TeacherReadTo create(TeacherUpdateTo teacherTo) {
        if (!securityService.isManager()) {
            throw new AccessDeniedException("Only managers can create teachers");
        }

        Teacher teacher = teacherMapper.toEntity(teacherTo);
        teacher.setActive(true);
        Teacher saved = teacherRepository.save(teacher);
        return teacherMapper.toDto(saved);
    }

    public TeacherReadTo update(Long id, TeacherUpdateTo teacherTo) {
        Teacher existing = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + id));

        // Проверка прав доступа
        if (securityService.isTeacher()) {
            Teacher currentTeacher = getCurrentTeacher();
            if (!existing.getId().equals(currentTeacher.getId())) {
                throw new AccessDeniedException("You can only update your own profile");
            }
        }

        teacherMapper.updateEntityFromDto(teacherTo, existing);
        Teacher updated = teacherRepository.save(existing);
        return teacherMapper.toDto(updated);
    }

    public void deactivate(Long id) {
        if (!securityService.isManager()) {
            throw new AccessDeniedException("Only managers can deactivate teachers");
        }

        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + id));

        teacher.setActive(false);
        teacherRepository.save(teacher);
    }

    @Transactional(readOnly = true)
    public List<TeacherReadTo> findByLanguage(Language language) {
        return teacherMapper.toDtoList(teacherRepository.findByLanguage(language));
    }

    private Teacher getCurrentTeacher() {
        String email = securityService.getCurrentUserEmail();
        return teacherRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Current teacher not found"));
    }

}
