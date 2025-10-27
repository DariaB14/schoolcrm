package com.example.schoolcrm.service;

import com.example.schoolcrm.dto.readDTO.LessonReadTo;
import com.example.schoolcrm.dto.updateDTO.LessonUpdateTo;
import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Lesson;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.enums.LessonStatus;
import com.example.schoolcrm.exception.AccessDeniedException;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.mapper.LessonMapper;
import com.example.schoolcrm.repositories.GroupRepository;
import com.example.schoolcrm.repositories.LessonRepository;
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
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LessonServiceTest {
    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private LessonMapper lessonMapper;

    @Mock
    private SecurityService securityService;

    @InjectMocks
    private LessonService lessonService;

    private Lesson lesson;
    private LessonReadTo lessonReadTo;
    private LessonUpdateTo lessonUpdateTo;
    private Group group;
    private Teacher teacher;

    @BeforeEach
    void setUp() {
        teacher = Teacher.builder()
                .id(1L)
                .firstName("Nick")
                .lastName("Brown")
                .email("nick@gmail.com")
                .build();

        group = Group.builder()
                .id(1L)
                .name("English For Younger")
                .teacher(teacher)
                .build();

        lesson = Lesson.builder()
                .id(1L)
                .group(group)
                .date(LocalDate.now().plusDays(1))
                .time(LocalTime.of(14, 0))
                .durationMinutes(60)
                .status(LessonStatus.PLANNED)
                .build();

        lessonReadTo = LessonReadTo.builder()
                .groupId(1L)
                .groupName("English For Younger")
                .lessonDate(LocalDate.now().plusDays(1))
                .lessonTime(LocalTime.of(14, 0))
                .durationMinutes(60)
                .status(LessonStatus.PLANNED)
                .teacherName("Nick Brown")
                .build();
        lessonReadTo.setId(1L);

        lessonUpdateTo = LessonUpdateTo.builder()
                .groupId(1L)
                .lessonDate(LocalDate.now().plusDays(2))
                .lessonTime(LocalTime.of(15, 0))
                .durationMinutes(90)
                .status(LessonStatus.CANCELLED)
                .build();
        lessonUpdateTo.setId(1L);
    }

    @Test
    void findAllLessonsByManager() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Lesson> lessonPage = new PageImpl<>(List.of(lesson));

        when(securityService.isManager()).thenReturn(true);
        when(lessonRepository.findAll(pageable)).thenReturn(lessonPage);
        when(lessonMapper.toDto(lesson)).thenReturn(lessonReadTo);

        Page<LessonReadTo> result = lessonService.findAll(0, 10);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(lessonReadTo);

        verify(securityService).isManager();
        verify(lessonRepository).findAll(pageable);
        verify(lessonMapper).toDto(lesson);
    }

    @Test
    void findAllLessonsByTeacher() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Lesson> lessonPage = new PageImpl<>(List.of(lesson));

        when(securityService.isManager()).thenReturn(false);
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentTeacher()).thenReturn(teacher);
        when(lessonRepository.findByGroup_Teacher(teacher, pageable)).thenReturn(lessonPage);
        when(lessonMapper.toDto(lesson)).thenReturn(lessonReadTo);

        Page<LessonReadTo> result = lessonService.findAll(0, 10);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);

        verify(securityService).isManager();
        verify(securityService).isTeacher();
        verify(securityService).getCurrentTeacher();
        verify(lessonRepository).findByGroup_Teacher(teacher, pageable);
    }

    @Test
    void findAllLessonsByNotManagerAndNotTeacher() {
        Pageable pageable = PageRequest.of(0, 10);

        when(securityService.isManager()).thenReturn(false);
        when(securityService.isTeacher()).thenReturn(false);

        Page<LessonReadTo> result = lessonService.findAll(0, 10);
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEmpty();

        verify(securityService).isManager();
        verify(securityService).isTeacher();
        verify(lessonRepository, never()).findByGroup_Teacher(any(), any());
    }

    @Test
    void findById() {
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));
        when(securityService.isTeacher()).thenReturn(false);
        when(lessonMapper.toDto(lesson)).thenReturn(lessonReadTo);

        LessonReadTo result = lessonService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(lessonReadTo);

        verify(lessonRepository).findById(1L);
        verify(securityService).isTeacher();
        verify(lessonMapper).toDto(lesson);
    }

    @Test
    void findByIdByTeacherWithAccess() {
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentTeacher()).thenReturn(teacher);
        when(lessonMapper.toDto(lesson)).thenReturn(lessonReadTo);

        LessonReadTo result = lessonService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(lessonReadTo);

        verify(lessonRepository).findById(1L);
        verify(securityService).isTeacher();
        verify(securityService).getCurrentTeacher();
    }

    @Test
    void findByIdByTeacherWithNotAccess() {
        Teacher otherTeacher = Teacher.builder().id(2L).build();
        Group otherGroup = Group.builder().id(2L).teacher(otherTeacher).build();
        Lesson otherLesson = Lesson.builder().id(1L).group(otherGroup).build();

        when(lessonRepository.findById(1L)).thenReturn(Optional.of(otherLesson));
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentTeacher()).thenReturn(teacher);

        assertThatThrownBy(() -> lessonService.findById(1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Access denied to this lesson");

        verify(lessonRepository).findById(1L);
        verify(securityService).isTeacher();
        verify(securityService).getCurrentTeacher();
    }

    @Test
    void findByIdWhenLessonNotFound(){
        when(lessonRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> lessonService.findById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Lesson not found with id: " + 1L);

        verify(lessonRepository).findById(1L);
        verify(securityService, never()).isTeacher();
    }

    @Test
    void createLesson(){
        when(lessonMapper.toEntity(lessonUpdateTo)).thenReturn(lesson);
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(lessonRepository.save(lesson)).thenReturn(lesson);
        when(lessonMapper.toDto(lesson)).thenReturn(lessonReadTo);

        LessonReadTo result=lessonService.create(lessonUpdateTo);

        assertThat(result).isNotNull();

        verify(lessonMapper).toEntity(lessonUpdateTo);
        verify(groupRepository).findById(1L);
        verify(lessonRepository).save(lesson);
        verify(lessonMapper).toDto(lesson);
    }

    @Test
    void createLessonWhenGroupNotFound(){
        when(lessonMapper.toEntity(lessonUpdateTo)).thenReturn(lesson);
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> lessonService.create(lessonUpdateTo))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Group not found with id: 1");

        verify(lessonRepository, never()).save(any());
    }

    @Test
    void updateLesson(){
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));
        when(lessonRepository.save(lesson)).thenReturn(lesson);
        when(lessonMapper.toDto(lesson)).thenReturn(lessonReadTo);

        LessonReadTo result = lessonService.update(1L, lessonUpdateTo);

        assertThat(result).isNotNull();
        verify(lessonRepository).findById(1L);
        verify(lessonMapper).updateEntityFromDto(lessonUpdateTo, lesson);
        verify(lessonRepository).save(lesson);

    }

    @Test
    void updateLessonWhenNotFound(){
        when(lessonRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> lessonService.update(1L, lessonUpdateTo))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Lesson not found with id: 1");

        verify(lessonRepository).findById(1L);
        verify(lessonMapper, never()).updateEntityFromDto(any(), any());
        verify(lessonRepository, never()).save(any());
    }

    @Test
    void updateLessonWhenGroupNotFound(){
        Group existingGroup = Group.builder().id(2L).build();
        Lesson existingLesson = Lesson.builder()
                .id(1L)
                .group(existingGroup)
                .date(LocalDate.now())
                .time(LocalTime.now())
                .durationMinutes(60)
                .status(LessonStatus.PLANNED)
                .build();

        when(lessonRepository.findById(1L)).thenReturn(Optional.of(existingLesson));
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> lessonService.update(1L, lessonUpdateTo))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Group not found with id: 1");

        verify(lessonRepository).findById(1L);
        verify(groupRepository).findById(1L);
        verify(lessonRepository, never()).save(any());
    }

    @Test
    void deleteLesson(){
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));

        lessonService.delete(1L);

        verify(lessonRepository).findById(1L);
        verify(lessonRepository).delete(lesson);
    }

    @Test
    void deleteLessonWhenNotFound(){
        when(lessonRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> lessonService.delete(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Lesson not found with id: 1");

        verify(lessonRepository, never()).delete(any());
    }

    @Test
    void findLessonByGroupIdByManager(){
        List<Lesson> lessons = List.of(lesson);
        List<LessonReadTo> lessonReadTos = List.of(lessonReadTo);

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(securityService.isTeacher()).thenReturn(false);
        when(lessonRepository.findByGroup(group)).thenReturn(lessons);
        when(lessonMapper.toDtoList(lessons)).thenReturn(lessonReadTos);

        List<LessonReadTo> result = lessonService.findByGroupId(1L);

        assertThat(result).hasSize(1);
        verify(securityService).isTeacher();
    }

    @Test
    void findLessonByGroupIdByTeacher(){
        List<Lesson> lessons = List.of(lesson);
        List<LessonReadTo> lessonReadTos = List.of(lessonReadTo);

        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentTeacher()).thenReturn(teacher);
        when(lessonRepository.findByGroup(group)).thenReturn(lessons);
        when(lessonMapper.toDtoList(lessons)).thenReturn(lessonReadTos);

        List<LessonReadTo> result = lessonService.findByGroupId(1L);

        assertThat(result).hasSize(1);
        verify(securityService).isTeacher();
        verify(securityService).getCurrentTeacher();
    }

    @Test
    void findByGroupIdByTeacherWithoutAccess() {
        Teacher otherTeacher = Teacher.builder().id(2L).build();
        Group otherGroup = Group.builder().id(1L).teacher(otherTeacher).build();

        when(groupRepository.findById(1L)).thenReturn(Optional.of(otherGroup));
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentTeacher()).thenReturn(teacher);

        assertThatThrownBy(() -> lessonService.findByGroupId(1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Access denied to this group");
    }

    @Test
    void findUpcomingLessonsByManager(){
        LocalDate today = LocalDate.now();
        List<Lesson> lessons = List.of(lesson);
        List<LessonReadTo> lessonReadTos = List.of(lessonReadTo);

        when(securityService.isManager()).thenReturn(true);
        when(lessonRepository.findByDateGreaterThanEqual(today)).thenReturn(lessons);
        when(lessonMapper.toDtoList(lessons)).thenReturn(lessonReadTos);

        List<LessonReadTo> result = lessonService.findUpcomingLessons();

        assertThat(result).hasSize(1);
        verify(lessonRepository).findByDateGreaterThanEqual(today);
    }

    @Test
    void findUpcomingLessonsByTeacher(){
        LocalDate today = LocalDate.now();
        List<Lesson> lessons = List.of(lesson);
        List<LessonReadTo> lessonReadTos = List.of(lessonReadTo);

        when(securityService.isManager()).thenReturn(false);
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentTeacher()).thenReturn(teacher);
        when(lessonRepository.findByGroupTeacherAndDateGreaterThanEqual(teacher, today)).thenReturn(lessons);
        when(lessonMapper.toDtoList(lessons)).thenReturn(lessonReadTos);

        List<LessonReadTo> result = lessonService.findUpcomingLessons();

        assertThat(result).hasSize(1);
        verify(lessonRepository).findByGroupTeacherAndDateGreaterThanEqual(teacher, today);
    }

    @Test
    void findUpcomingLessonsByTeacherWithoutAccess(){
        LocalDate today = LocalDate.now();

        when(securityService.isManager()).thenReturn(false);
        when(securityService.isTeacher()).thenReturn(true);
        when(securityService.getCurrentTeacher()).thenReturn(teacher);
        when(lessonRepository.findByGroupTeacherAndDateGreaterThanEqual(teacher, today))
                .thenReturn(Collections.emptyList());

        List<LessonReadTo> result = lessonService.findUpcomingLessons();

        assertThat(result).isEmpty();
        verify(lessonRepository).findByGroupTeacherAndDateGreaterThanEqual(teacher, today);
    }

    @Test
    void updateStatus() {
        LessonStatus newStatus = LessonStatus.COMPLETED;
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));
        when(lessonRepository.save(lesson)).thenReturn(lesson);
        when(lessonMapper.toDto(lesson)).thenReturn(lessonReadTo);

        LessonReadTo result = lessonService.updateStatus(1L, newStatus);

        assertThat(result).isNotNull();
        assertThat(lesson.getStatus()).isEqualTo(newStatus);
        verify(lessonRepository).save(lesson);
    }

    @Test
    void updateStatusWhenLessonNotFound() {
        LessonStatus newStatus = LessonStatus.COMPLETED;
        when(lessonRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> lessonService.updateStatus(1L, newStatus))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Lesson not found with id: 1");
    }
}
