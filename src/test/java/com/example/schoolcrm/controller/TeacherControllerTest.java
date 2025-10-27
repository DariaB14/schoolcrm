package com.example.schoolcrm.controller;

import com.example.schoolcrm.config.SecurityConfig;
import com.example.schoolcrm.dto.readDTO.TeacherReadTo;
import com.example.schoolcrm.dto.updateDTO.TeacherUpdateTo;
import com.example.schoolcrm.exception.AccessDeniedException;
import com.example.schoolcrm.repositories.UserRepository;
import com.example.schoolcrm.util.GlobalExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static com.example.schoolcrm.util.SecurityUtil.withCsrf;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.schoolcrm.service.TeacherService;
import com.example.schoolcrm.enums.Language;
import com.example.schoolcrm.exception.EntityNotFoundException;

@WebMvcTest(controllers = TeacherController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class TeacherControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TeacherService teacherService;

    @MockBean
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private TeacherReadTo teacherReadTo;
    private TeacherUpdateTo teacherUpdateTo;

    @BeforeEach
    void setUp() {
        teacherReadTo = TeacherReadTo.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1234567890")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("50.00"))
                .active(true)
                .groups(Collections.emptyList())
                .build();
        teacherReadTo.setId(1L);

        teacherUpdateTo = TeacherUpdateTo.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1234567890")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("50.00"))
                .build();
        teacherUpdateTo.setId(1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getAllTeachers() throws Exception {
        Page<TeacherReadTo> page = new PageImpl<>(List.of(teacherReadTo));
        when(teacherService.findAll(0, 10)).thenReturn(page);


        mockMvc.perform(get("/api/teachers")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].firstName").value("John"))
                .andExpect(jsonPath("$.content[0].lastName").value("Doe"))
                .andExpect(jsonPath("$.content[0].email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.content[0].language").value("ENGLISH"));

        verify(teacherService).findAll(0, 10);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getTeacher() throws Exception {
        when(teacherService.findById(1L)).thenReturn(teacherReadTo);

        mockMvc.perform(get("/api/teachers/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.language").value("ENGLISH"));

        verify(teacherService).findById(1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getTeacherWhenTeacherNotFound() throws Exception {
        when(teacherService.findById(1L))
                .thenThrow(new EntityNotFoundException("Teacher not found with id: 1"));

        mockMvc.perform(get("/api/teachers/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Teacher not found with id: 1"));

        verify(teacherService).findById(1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getTeachersByLanguage() throws Exception {
        when(teacherService.findByLanguage(Language.ENGLISH))
                .thenReturn(List.of(teacherReadTo));

        mockMvc.perform(get("/api/teachers/language/ENGLISH")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].language").value("ENGLISH"))
                .andExpect(jsonPath("$[0].firstName").value("John"));

        verify(teacherService).findByLanguage(Language.ENGLISH);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createTeacherWithValidData() throws Exception {
        TeacherUpdateTo createRequest = TeacherUpdateTo.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .phone("+0987654321")
                .language(Language.SPANISH)
                .hourlyRate(new BigDecimal("45.00"))
                .build();

        TeacherReadTo createdTeacher = TeacherReadTo.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .phone("+0987654321")
                .language(Language.SPANISH)
                .hourlyRate(new BigDecimal("45.00"))
                .active(true)
                .groups(Collections.emptyList())
                .build();
        createdTeacher.setId(2L);

        when(teacherService.create(any(TeacherUpdateTo.class))).thenReturn(createdTeacher);

        mockMvc.perform(post("/api/teachers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated());

        verify(teacherService).create(any(TeacherUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createTeacherWithInvalidData() throws Exception {
        TeacherUpdateTo invalidRequest = TeacherUpdateTo.builder()
                .firstName("")
                .lastName("")
                .email("invalid-email")
                .hourlyRate(new BigDecimal("-10.00"))
                .build();

        mockMvc.perform(post("/api/teachers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        verify(teacherService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void updateTeacherWithValidData() throws Exception {
        TeacherUpdateTo updateRequest = TeacherUpdateTo.builder()
                .firstName("John")
                .lastName("Doe Updated")
                .email("john.updated@example.com")
                .phone("+1234567890")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("55.00"))
                .build();

        TeacherReadTo updatedTeacher = TeacherReadTo.builder()
                .firstName("John")
                .lastName("Doe Updated")
                .email("john.updated@example.com")
                .phone("+1234567890")
                .language(Language.ENGLISH)
                .hourlyRate(new BigDecimal("55.00"))
                .active(true)
                .groups(Collections.emptyList())
                .build();
        updatedTeacher.setId(1L);

        when(teacherService.update(eq(1L), any(TeacherUpdateTo.class))).thenReturn(updatedTeacher);

        mockMvc.perform(withCsrf(put("/api/teachers/1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.lastName").value("Doe Updated"))
                .andExpect(jsonPath("$.email").value("john.updated@example.com"))
                .andExpect(jsonPath("$.hourlyRate").value(55.00));

        verify(teacherService).update(eq(1L), any(TeacherUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void updateTeacherWithInvalidData() throws Exception {
        TeacherUpdateTo invalidRequest = TeacherUpdateTo.builder()
                .firstName("")
                .lastName("")
                .hourlyRate(new BigDecimal("-5.00"))
                .build();

        mockMvc.perform(withCsrf(put("/api/teachers/1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(teacherService, never()).update(anyLong(), any());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void deactivateTeacher() throws Exception {
        doNothing().when(teacherService).deactivate(1L);

        mockMvc.perform(withCsrf(patch("/api/teachers/1/deactivate"))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(teacherService).deactivate(1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void deactivateTeacherWhenTeacherNotFound() throws Exception {
        doThrow(new EntityNotFoundException("Teacher not found with id: 1"))
                .when(teacherService).deactivate(1L);

        mockMvc.perform(patch("/api/teachers/1/deactivate")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Teacher not found with id: 1"));

        verify(teacherService).deactivate(1L);
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void getAllTeachersByUnauthorizedUser() throws Exception {
        mockMvc.perform(get("/api/teachers")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(teacherService, never()).findAll(anyInt(), anyInt());
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void createTeacherByNotManager() throws Exception {
        when(teacherService.create(any(TeacherUpdateTo.class)))
                .thenThrow(new AccessDeniedException("Only managers can create teachers"));

        mockMvc.perform(post("/api/teachers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(teacherUpdateTo)))
                .andExpect(status().isForbidden());
    }

}