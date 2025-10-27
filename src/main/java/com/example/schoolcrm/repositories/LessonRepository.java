package com.example.schoolcrm.repositories;

import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Lesson;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.enums.LessonStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByGroup(Group group);
    Page<Lesson> findByGroup_Teacher(Teacher teacher, Pageable pageable);
    List<Lesson> findByDateGreaterThanEqual(LocalDate date);

    @Query("SELECT l FROM Lesson l WHERE l.group.teacher = :teacher AND l.date >= :date")
    List<Lesson> findByGroupTeacherAndDateGreaterThanEqual(@Param("teacher") Teacher teacher,
                                                           @Param("date") LocalDate date);
}