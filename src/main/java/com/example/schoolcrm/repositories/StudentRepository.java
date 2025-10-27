package com.example.schoolcrm.repositories;

import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Parent;
import com.example.schoolcrm.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByGroups_Id(Long groupId);

}
