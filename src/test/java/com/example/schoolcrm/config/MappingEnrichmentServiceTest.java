package com.example.schoolcrm.config;

import com.example.schoolcrm.dto.readDTO.*;
import com.example.schoolcrm.entity.*;
import com.example.schoolcrm.enums.Language;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class MappingEnrichmentServiceTest {
    private final MappingEnrichmentService service = new MappingEnrichmentService();

    @Test
    void enrichGroupDto_setsFields_whenGroupHasData() {
        // given
        Teacher teacher = Teacher.builder().id(11L).firstName("Ivan").lastName("Petrov").language(Language.ENGLISH).build();
        Student student = Student.builder().id(42L).firstName("Ann").lastName("Li").isChild(true).build();
        Lesson lesson = Lesson.builder().date(LocalDate.of(2024, 6, 1)).time(LocalTime.of(10, 30)).durationMinutes(60).build();

        Group group = Group.builder()
                .id(100L)
                .name("Math")
                .students(List.of(student))
                .schedule(List.of(lesson))
                .teacher(teacher)
                .build();

        GroupReadTo dto = new GroupReadTo();

        // when
        service.enrichGroupDto(group, dto);

        // then
        assertThat(dto.getStudents()).isNotNull();
        assertThat(dto.getStudents()).hasSize(1);
        assertThat(dto.getSchedule()).hasSize(1);
        assertThat(dto.getTeacher()).isNotNull();
        assertThat(dto.getTeacher().getFirstName()).isEqualTo("Ivan");
        assertThat(dto.getStudents().get(0).getFirstName()).isEqualTo("Ann");
    }

    @Test
    void enrichLessonDto_setsTeacherNameAndGroupName() {
        // given
        Teacher teacher = Teacher.builder().id(1L).firstName("Al").lastName("Cher").build();
        Group group = Group.builder().id(2L).name("GroupA").teacher(teacher).build();
        Lesson lesson = Lesson.builder().id(3L).group(group).build();

        LessonReadTo dto = new LessonReadTo();

        // when
        service.enrichLessonDto(lesson, dto);

        // then
        assertThat(dto.getTeacherName()).isEqualTo("Al Cher");
        assertThat(dto.getGroupName()).isEqualTo("GroupA");
    }

    @Test
    void enrichPaymentDto_setsNames() {
        // given
        Student student = Student.builder().id(4L).firstName("Bob").lastName("Marley").build();
        Group group = Group.builder().id(5L).name("IT").build();
        Payment payment = Payment.builder().id(6L).student(student).group(group).build();

        PaymentReadTo dto = new PaymentReadTo();

        // when
        service.enrichPaymentDto(payment, dto);

        // then
        assertThat(dto.getStudentName()).isEqualTo("Bob Marley");
        assertThat(dto.getGroupName()).isEqualTo("IT");
    }

    @Test
    void enrichTeacherDto_setsGroups() {
        // given
        Group group = Group.builder().id(7L).name("Science").language(Language.ENGLISH).build();
        Teacher teacher = Teacher.builder().id(8L).groups(List.of(group)).build();

        TeacherReadTo dto = new TeacherReadTo();

        // when
        service.enrichTeacherDto(teacher, dto);

        // then
        assertThat(dto.getGroups()).hasSize(1);
        assertThat(dto.getGroups().get(0).getName()).isEqualTo("Science");
    }

    @Test
    void enrichStudentDto_setsGroupsAndParent() {
        // given
        Parent parent = Parent.builder().id(9L).firstName("Mama").lastName("P").email("a@b.com").phone("123").build();
        Group group = Group.builder().id(10L).name("Art").language(Language.ENGLISH).build();
        Student student = Student.builder().id(11L).parent(parent).groups(List.of(group)).build();

        StudentReadTo dto = new StudentReadTo();

        // when
        service.enrichStudentDto(student, dto);

        // then
        assertThat(dto.getGroups()).hasSize(1);
        assertThat(dto.getParent()).isNotNull();
        assertThat(dto.getParent().getFirstName()).isEqualTo("Mama");
    }

    @Test
    void enrichParentDto_setsChildren() {
        // given
        Student student = Student.builder().id(12L).firstName("Son").lastName("P").isChild(true).build();
        Parent parent = Parent.builder().id(13L).students(List.of(student)).build();

        ParentReadTo dto = new ParentReadTo();

        // when
        service.enrichParentDto(parent, dto);

        // then
        assertThat(dto.getChildren()).hasSize(1);
        assertThat(dto.getChildren().get(0).getFirstName()).isEqualTo("Son");
    }


}