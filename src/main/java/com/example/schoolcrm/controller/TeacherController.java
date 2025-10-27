package com.example.schoolcrm.controller;

import com.example.schoolcrm.dto.readDTO.TeacherReadTo;
import com.example.schoolcrm.dto.updateDTO.TeacherUpdateTo;
import com.example.schoolcrm.enums.Language;
import com.example.schoolcrm.service.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
@Tag(name = "Teachers", description = "Управление учителями")
public class TeacherController {
    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @Operation(summary = "Получить всех учителей")
    @GetMapping
    public ResponseEntity<Page<TeacherReadTo>> getAllTeachers(@RequestParam(defaultValue = "0") int page,
                                                              @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(teacherService.findAll(page, size));
    }

    @Operation(summary = "Получить учителя по ID")
    @GetMapping("/{id}")
    public ResponseEntity<TeacherReadTo> getTeacher(@PathVariable Long id) {
        return ResponseEntity.ok(teacherService.findById(id));
    }

    @Operation(summary = "Получить учителей по языку")
    @GetMapping("/language/{language}")
    public ResponseEntity<List<TeacherReadTo>> getTeachersByLanguage(@PathVariable Language language) {
        return ResponseEntity.ok(teacherService.findByLanguage(language));
    }

    @Operation(summary = "Создать учителя")
    @PostMapping
    public ResponseEntity<TeacherReadTo> createTeacher(@Valid @RequestBody TeacherUpdateTo teacherTo) {
        TeacherReadTo created = teacherService.create(teacherTo);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Обновить учителя")
    @PutMapping("/{id}")
    public ResponseEntity<TeacherReadTo> updateTeacher(@PathVariable Long id,
                                                       @Valid @RequestBody TeacherUpdateTo teacherTo) {
        return ResponseEntity.ok(teacherService.update(id, teacherTo));
    }

    @Operation(summary = "Сделать учителя не активным")
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateTeacher(@PathVariable Long id) {
        teacherService.deactivate(id);
        return ResponseEntity.ok().build();
    }
}
