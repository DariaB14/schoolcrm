package com.example.schoolcrm.controller;

import com.example.schoolcrm.dto.readDTO.ParentReadTo;
import com.example.schoolcrm.dto.updateDTO.ParentUpdateTo;
import com.example.schoolcrm.service.ParentService;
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
@RequestMapping("/api/parents")
@Tag(name = "Parents", description = "Управление родителями")
public class ParentController {

    private final ParentService parentService;

    public ParentController(ParentService parentService) {
        this.parentService = parentService;
    }

    @Operation(summary = "Получить всех родителей")
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Page<ParentReadTo>> getAllParents(@RequestParam(defaultValue = "0") int page,
                                                            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(parentService.findAll(page, size));
    }

    @Operation(summary = "Получить родителя по id")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ParentReadTo> getParent(@PathVariable Long id) {
        return ResponseEntity.ok(parentService.findById(id));
    }

    @Operation(summary = "Получить родителя по студенту")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ParentReadTo> getParentByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(parentService.findByStudentId(studentId));
    }

    @Operation(summary = "Создать родителя")
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ParentReadTo> createParent(@Valid @RequestBody ParentUpdateTo parentTo) {
        ParentReadTo created = parentService.create(parentTo);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Обновить родителя")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ParentReadTo> updateParent(@PathVariable Long id,
                                                     @Valid @RequestBody ParentUpdateTo parentTo) {
        return ResponseEntity.ok(parentService.update(id, parentTo));
    }

    @Operation(summary = "Добавить ребенка родителю")
    @PostMapping("/{parentId}/children/{studentId}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> addChildToParent(@PathVariable Long parentId,
                                                 @PathVariable Long studentId) {
        parentService.addChildToParent(parentId, studentId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Удалить родителя")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> deleteParent(@PathVariable Long id) {
        parentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
