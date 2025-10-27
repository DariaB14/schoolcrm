package com.example.schoolcrm.service;

import com.example.schoolcrm.dto.readDTO.GroupReadTo;
import com.example.schoolcrm.dto.updateDTO.GroupUpdateTo;
import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Student;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.exception.AccessDeniedException;
import com.example.schoolcrm.exception.BusinessException;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.repositories.GroupRepository;
import com.example.schoolcrm.repositories.StudentRepository;
import com.example.schoolcrm.repositories.TeacherRepository;
import lombok.RequiredArgsConstructor;
import com.example.schoolcrm.mapper.GroupMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class GroupService {
    private final GroupRepository groupRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final GroupMapper groupMapper;
    private final SecurityService securityService;

    @Transactional(readOnly = true)
    public Page<GroupReadTo> findAll(int page, int size) {
        Pageable pageable= PageRequest.of(page, size);
        Page<Group> groups;
        if (securityService.isManager()) {
            groups = groupRepository.findAll(pageable);
        } else if (securityService.isTeacher()) {
            Teacher teacher = securityService.getCurrentTeacher();
            groups = groupRepository.findByTeacher(teacher, pageable);
        } else {
            return Page.empty(pageable);
        }
        return groups.map(groupMapper::toDto);
    }

    @Transactional(readOnly = true)
    public GroupReadTo findById(Long id) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Group not found with id: " + id));
        checkGroupAccess(group);

        return groupMapper.toDto(group);
    }

    public GroupReadTo create(GroupUpdateTo groupTo) {
        if (!securityService.isManager()) {
            throw new AccessDeniedException("Only managers can create groups");
        }

        Group group = groupMapper.toEntity(groupTo);

        Teacher teacher = teacherRepository.findById(groupTo.getTeacherId())
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + groupTo.getTeacherId()));
        group.setTeacher(teacher);

        Group saved = groupRepository.save(group);
        return groupMapper.toDto(saved);
    }

    public void addStudentToGroup(Long groupId, Long studentId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group not found with id: " + groupId));
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));

        checkGroupAccess(group);

        if (group.getStudents().contains(student)) {
            throw new BusinessException("Student already in group");
        }

        group.getStudents().add(student);
        groupRepository.save(group);
    }

    public void removeStudentFromGroup(Long groupId, Long studentId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group not found with id: " + groupId));
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));

        checkGroupAccess(group);

        if (!group.getStudents().contains(student)) {
            throw new BusinessException("Student is not in this group");
        }

        group.getStudents().remove(student);
        groupRepository.save(group);
    }

    private void checkGroupAccess(Group group) {
        if (securityService.isTeacher()) {
            Teacher currentTeacher = securityService.getCurrentTeacher();
            if (!group.getTeacher().getId().equals(currentTeacher.getId())) {
                throw new AccessDeniedException("Access denied to this group");
            }
        }
    }
}
