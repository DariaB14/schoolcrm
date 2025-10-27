package com.example.schoolcrm.controller;

import com.example.schoolcrm.dto.readDTO.GroupReadTo;
import com.example.schoolcrm.dto.updateDTO.GroupUpdateTo;
import com.example.schoolcrm.service.GroupService;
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
@RequestMapping("/api/groups")
@Tag(name = "Groups", description = "Управление группами")
public class GroupController {
    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @Operation(summary = "Получить все группы")
    @GetMapping
    public ResponseEntity<Page<GroupReadTo>> getAllGroups(@RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(groupService.findAll(page, size));
    }

    @Operation(summary = "Получить группу по ID")
    @GetMapping("/{id}")
    public ResponseEntity<GroupReadTo> getGroup(@PathVariable Long id) {
        return ResponseEntity.ok(groupService.findById(id));
    }

    @Operation(summary = "Создать новую группу")
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<GroupReadTo> createGroup(@Valid @RequestBody GroupUpdateTo groupTo) {
        GroupReadTo created = groupService.create(groupTo);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Добавить студента в группу")
    @PostMapping("/{groupId}/students/{studentId}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> addStudentToGroup(@PathVariable Long groupId,
                                                  @PathVariable Long studentId) {
        groupService.addStudentToGroup(groupId, studentId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Удалить студента из группы")
    @DeleteMapping("/{groupId}/students/{studentId}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> removeStudentFromGroup(@PathVariable Long groupId,
                                                       @PathVariable Long studentId) {
        groupService.removeStudentFromGroup(groupId, studentId);
        return ResponseEntity.ok().build();
    }
}
