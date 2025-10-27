package com.example.schoolcrm.controller;

import com.example.schoolcrm.dto.readDTO.StudentReadTo;
import com.example.schoolcrm.dto.updateDTO.StudentUpdateTo;
import com.example.schoolcrm.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "Управление студентами")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @Operation(summary = "Получить всех студентов")
    @GetMapping
    public ResponseEntity<Page<StudentReadTo>> getAllStudents(@RequestParam(defaultValue = "0") int page,
                                                              @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(studentService.findAll(page, size));
    }

    @Operation(summary = "Получить студента по ID")
    @GetMapping("/{id}")
    public ResponseEntity<StudentReadTo> getStudent(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.findById(id));
    }

    @Operation(summary = "Cоздать студента")
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<StudentReadTo> createStudent(@Valid @RequestBody StudentUpdateTo studentTo) {
        StudentReadTo created = studentService.create(studentTo);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Обновить студента")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<StudentReadTo> updateStudent(@PathVariable Long id,
                                                       @Valid @RequestBody StudentUpdateTo studentTo) {
        return ResponseEntity.ok(studentService.update(id, studentTo));
    }

    @Operation(summary = "Удалить студента")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Получить студента по группе")
    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<StudentReadTo>> getStudentsByGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok(studentService.findByGroupId(groupId));
    }

}
