package com.example.schoolcrm.repositories;

import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Payment;
import com.example.schoolcrm.entity.Student;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByPeriod(String period);
    List<Payment> findByStudent(Student student);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.period = :period AND p.status = 'COMPLETED'")
    BigDecimal getTotalRevenueForPeriod(@Param("period") String period);
}
