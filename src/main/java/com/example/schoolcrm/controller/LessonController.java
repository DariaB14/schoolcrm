package com.example.schoolcrm.controller;

import com.example.schoolcrm.dto.readDTO.LessonReadTo;
import com.example.schoolcrm.dto.updateDTO.LessonUpdateTo;
import com.example.schoolcrm.enums.LessonStatus;
import com.example.schoolcrm.service.LessonService;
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
@RequestMapping("/api/lessons")
@Tag(name = "Lessons", description = "Управление уроками")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @Operation(summary = "Получить все уроки")
    @GetMapping
    public ResponseEntity<Page<LessonReadTo>> getAllLessons(@RequestParam(defaultValue = "0") int page,
                                                            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(lessonService.findAll(page, size));
    }

    @Operation(summary = "Получить урок по id")
    @GetMapping("/{id}")
    public ResponseEntity<LessonReadTo> getLesson(@PathVariable Long id) {
        return ResponseEntity.ok(lessonService.findById(id));
    }

    @Operation(summary = "Получить уроки по группе")
    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<LessonReadTo>> getLessonsByGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok(lessonService.findByGroupId(groupId));
    }

    @Operation(summary = "Получить ближайшие уроки")
    @GetMapping("/upcoming")
    public ResponseEntity<List<LessonReadTo>> getUpcomingLessons() {
        return ResponseEntity.ok(lessonService.findUpcomingLessons());
    }

    @Operation(summary = "Создать урок")
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<LessonReadTo> createLesson(@Valid @RequestBody LessonUpdateTo lessonTo) {
        LessonReadTo created = lessonService.create(lessonTo);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Обновить урок")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<LessonReadTo> updateLesson(@PathVariable Long id,
                                                     @Valid @RequestBody LessonUpdateTo lessonTo) {
        return ResponseEntity.ok(lessonService.update(id, lessonTo));
    }

    @Operation(summary = "Обновить статус урока")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<LessonReadTo> updateLessonStatus(@PathVariable Long id,
                                                           @RequestParam LessonStatus status) {
        return ResponseEntity.ok(lessonService.updateStatus(id, status));
    }

    @Operation(summary = "Удалить урок")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        lessonService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
