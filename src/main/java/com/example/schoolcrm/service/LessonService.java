package com.example.schoolcrm.service;

import com.example.schoolcrm.dto.readDTO.LessonReadTo;
import com.example.schoolcrm.dto.updateDTO.LessonUpdateTo;
import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Lesson;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.enums.LessonStatus;
import com.example.schoolcrm.exception.AccessDeniedException;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.repositories.GroupRepository;
import com.example.schoolcrm.repositories.LessonRepository;
import com.example.schoolcrm.repositories.TeacherRepository;
import lombok.RequiredArgsConstructor;
import com.example.schoolcrm.mapper.LessonMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class LessonService {
    private final LessonRepository lessonRepository;
    private final GroupRepository groupRepository;
    private final LessonMapper lessonMapper;
    private final SecurityService securityService;

    @Transactional(readOnly = true)
    public Page<LessonReadTo> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Lesson> lessons;
        if (securityService.isManager()) {
            lessons = lessonRepository.findAll(pageable);
        } else if (securityService.isTeacher()) {
            Teacher teacher = getCurrentTeacher();
            lessons = lessonRepository.findByGroup_Teacher(teacher, pageable);
        } else {
            return Page.empty(pageable);
        }
        return lessons.map(lessonMapper::toDto);

    }

    @Transactional(readOnly = true)
    public LessonReadTo findById(Long id) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found with id: " + id));

        checkLessonAccess(lesson);

        return lessonMapper.toDto(lesson);
    }

    public LessonReadTo create(LessonUpdateTo lessonTo) {
        Lesson lesson = lessonMapper.toEntity(lessonTo);

        Group group = groupRepository.findById(lessonTo.getGroupId())
                .orElseThrow(() -> new EntityNotFoundException("Group not found with id: " + lessonTo.getGroupId()));
        lesson.setGroup(group);

        Lesson saved = lessonRepository.save(lesson);
        return lessonMapper.toDto(saved);
    }

    public LessonReadTo update(Long id, LessonUpdateTo lessonTo) {
        Lesson existing = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found with id: " + id));

        lessonMapper.updateEntityFromDto(lessonTo, existing);

        if (lessonTo.getGroupId() != null && !lessonTo.getGroupId().equals(existing.getGroup().getId())) {
            Group group = groupRepository.findById(lessonTo.getGroupId())
                    .orElseThrow(() -> new EntityNotFoundException("Group not found with id: " + lessonTo.getGroupId()));
            existing.setGroup(group);
        }

        Lesson updated = lessonRepository.save(existing);
        return lessonMapper.toDto(updated);
    }

    public void delete(Long id) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found with id: " + id));

        lessonRepository.delete(lesson);
    }

    @Transactional(readOnly = true)
    public List<LessonReadTo> findByGroupId(Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group not found with id: " + groupId));

        checkGroupAccess(group);

        List<Lesson> lessons = lessonRepository.findByGroup(group);
        return lessonMapper.toDtoList(lessons);
    }

    @Transactional(readOnly = true)
    public List<LessonReadTo> findUpcomingLessons() {
        LocalDate today = LocalDate.now();
        List<Lesson> lessons;

        if (securityService.isManager()) {
            lessons = lessonRepository.findByDateGreaterThanEqual(today);
        } else if (securityService.isTeacher()) {
            Teacher teacher = getCurrentTeacher();
            lessons = lessonRepository.findByGroupTeacherAndDateGreaterThanEqual(teacher, today);
        } else {
            return Collections.emptyList();
        }

        return lessonMapper.toDtoList(lessons);
    }

    public LessonReadTo updateStatus(Long id, LessonStatus status) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found with id: " + id));

        lesson.setStatus(status);

        Lesson updated = lessonRepository.save(lesson);
        return lessonMapper.toDto(updated);

    }

    private void checkLessonAccess(Lesson lesson) {
        if (securityService.isTeacher()) {
            Teacher currentTeacher = getCurrentTeacher();
            if (lesson.getGroup() == null || lesson.getGroup().getTeacher() == null ||
                    !lesson.getGroup().getTeacher().getId().equals(currentTeacher.getId())) {
                throw new AccessDeniedException("Access denied to this lesson");
            }
        }
    }

    private void checkGroupAccess(Group group) {
        if (securityService.isTeacher()) {
            Teacher currentTeacher = getCurrentTeacher();
            if (!group.getTeacher().getId().equals(currentTeacher.getId())) {
                throw new AccessDeniedException("Access denied to this group");
            }
        }
    }

    private Teacher getCurrentTeacher() {
        return securityService.getCurrentTeacher();
    }
}
