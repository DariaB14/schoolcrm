package com.example.schoolcrm.repositories;

import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.enums.Language;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
    Page<Group> findByTeacher(Teacher teacher, Pageable pageable);
}