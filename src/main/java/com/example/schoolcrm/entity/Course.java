package com.example.schoolcrm.entity;

import com.example.schoolcrm.enums.Language;
import com.example.schoolcrm.enums.LanguageLevel;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "level")
    @Enumerated(EnumType.STRING)
    private LanguageLevel level;

    @Column(name = "description")
    private String description;

    @Column(name = "price_per_month")
    private BigDecimal pricePerMonth;

    @Column(name = "active")
    private Boolean active = true;
}
