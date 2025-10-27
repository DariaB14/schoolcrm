package com.example.schoolcrm.config;

import com.example.schoolcrm.dto.info.GroupInfoTo;
import com.example.schoolcrm.dto.info.LessonScheduleTo;
import com.example.schoolcrm.dto.info.StudentInfoTo;
import com.example.schoolcrm.dto.info.TeacherInfoTo;
import com.example.schoolcrm.dto.readDTO.*;
import com.example.schoolcrm.entity.*;
import org.mapstruct.MappingTarget;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class MappingEnrichmentService {
    public void enrichGroupDto(Group group, @MappingTarget GroupReadTo dto) {
        if (group.getStudents() != null) {
            dto.setStudents(mapStudentsToInfo(group.getStudents()));
        }
        if (group.getSchedule() != null) {
            dto.setSchedule(mapLessonsToSchedule(group.getSchedule()));
        }
        if (group.getTeacher() != null) {
            dto.setTeacher(mapTeacherToInfo(group.getTeacher()));
        }
    }

    public void enrichLessonDto(Lesson lesson, @MappingTarget LessonReadTo dto) {
        if (lesson.getGroup() != null && lesson.getGroup().getTeacher() != null) {
            Teacher teacher = lesson.getGroup().getTeacher();
            dto.setTeacherName(teacher.getFirstName() + " " + teacher.getLastName());
        }
        if (lesson.getGroup() != null) {
            dto.setGroupName(lesson.getGroup().getName());
        }
    }

    public void enrichPaymentDto(Payment payment, @MappingTarget PaymentReadTo dto) {
        if (payment.getStudent() != null) {
            dto.setStudentName(payment.getStudent().getFirstName() + " " + payment.getStudent().getLastName());
        }
        if (payment.getGroup() != null) {
            dto.setGroupName(payment.getGroup().getName());
        }
    }

    public void enrichTeacherDto(Teacher teacher, @MappingTarget TeacherReadTo dto) {
        if (teacher.getGroups() != null) {
            dto.setGroups(mapGroupsToInfo(teacher.getGroups()));
        }
    }

    public void enrichStudentDto(Student student, @MappingTarget StudentReadTo dto) {
        if (student.getGroups() != null) {
            dto.setGroups(mapGroupsToInfo(student.getGroups()));
        }
        if (student.getParent() != null) {
            dto.setParent(mapParentToDto(student.getParent()));
        }
    }

    public void enrichParentDto(Parent parent, @MappingTarget ParentReadTo dto) {
        if (parent.getStudents() != null) {
            dto.setChildren(mapStudentsToInfo(parent.getStudents()));
        }
    }

    private TeacherInfoTo mapTeacherToInfo(Teacher teacher) {
        if (teacher == null) return null;

        TeacherInfoTo dto = TeacherInfoTo.builder()
                .firstName(teacher.getFirstName())
                .lastName(teacher.getLastName())
                .language(teacher.getLanguage())
                .build();
        dto.setId(teacher.getId());
        return dto;
    }

    private List<StudentInfoTo> mapStudentsToInfo(List<Student> students) {
        return students.stream()
                .map(student -> {
                    StudentInfoTo dto = StudentInfoTo.builder()
                            .firstName(student.getFirstName())
                            .lastName(student.getLastName())
                            .isChild(student.getIsChild())
                            .parentName(student.getParent() != null ?
                                    student.getParent().getFirstName() + " " + student.getParent().getLastName() : null)
                            .build();
                    dto.setId(student.getId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    private List<GroupInfoTo> mapGroupsToInfo(List<Group> groups) {
        return groups.stream()
                .map(group -> {
                    GroupInfoTo dto = GroupInfoTo.builder()
                            .name(group.getName())
                            .language(group.getLanguage())
                            .build();
                    dto.setId(group.getId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    private List<LessonScheduleTo> mapLessonsToSchedule(List<Lesson> lessons) {
        return lessons.stream()
                .map(lesson -> LessonScheduleTo.builder()
                        .dayOfWeek(lesson.getDate().getDayOfWeek())
                        .startTime(lesson.getTime())
                        .endTime(lesson.getTime().plusMinutes(lesson.getDurationMinutes()))
                        .build())
                .distinct()
                .collect(Collectors.toList());
    }

    private ParentReadTo mapParentToDto(Parent parent) {
        if (parent == null) return null;

        ParentReadTo dto = ParentReadTo.builder()
                .firstName(parent.getFirstName())
                .lastName(parent.getLastName())
                .email(parent.getEmail())
                .phone(parent.getPhone())
                .children(Collections.emptyList())
                .build();
        dto.setId(parent.getId());
        return dto;
    }
}