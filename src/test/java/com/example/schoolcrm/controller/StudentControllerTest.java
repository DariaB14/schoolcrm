package com.example.schoolcrm.controller;

import com.example.schoolcrm.config.SecurityConfig;
import com.example.schoolcrm.dto.readDTO.StudentReadTo;
import com.example.schoolcrm.dto.updateDTO.StudentUpdateTo;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.repositories.UserRepository;
import com.example.schoolcrm.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = StudentController.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(SecurityConfig.class)
@WithMockUser
class StudentControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private StudentReadTo studentReadTo;
    private StudentUpdateTo studentUpdateTo;

    private MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder builder) {
        return builder.with(csrf());
    }

    @BeforeEach
    void setUp() {
        studentReadTo = StudentReadTo.builder()
                .firstName("Student")
                .lastName("Test")
                .birthDate(LocalDate.of(2010, 1, 1))
                .email("student@example.com")
                .phone("1234567890")
                .isChild(true)
                .active(true)
                .parentId(1L)
                .groups(Collections.emptyList())
                .build();
        studentReadTo.setId(1L);

        studentUpdateTo = StudentUpdateTo.builder()
                .firstName("Student")
                .lastName("Test")
                .birthDate(LocalDate.of(2010, 1, 1))
                .email("student@example.com")
                .phone("1234567890")
                .isChild(true)
                .parentId(1L)
                .build();
    }

    @Test
    @WithMockUser(roles = {"MANAGER", "TEACHER"})
    void getAllStudents() throws Exception {
        Page<StudentReadTo> page = new PageImpl<>(List.of(studentReadTo));
        when(studentService.findAll(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/students")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].firstName").value("Student"))
                .andExpect(jsonPath("$.content[0].lastName").value("Test"));

        verify(studentService).findAll(0, 10);
    }

    @Test
    @WithMockUser(roles = {"MANAGER", "TEACHER"})
    void getStudent() throws Exception {
        when(studentService.findById(1L)).thenReturn(studentReadTo);

        mockMvc.perform(get("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Student"))
                .andExpect(jsonPath("$.lastName").value("Test"));

        verify(studentService).findById(1L);
    }

    @Test
    @WithMockUser(roles = {"MANAGER", "TEACHER"})
    void getStudentWhenNotFound_() throws Exception {
        when(studentService.findById(999L))
                .thenThrow(new EntityNotFoundException("Student not found with id: 999"));

        mockMvc.perform(get("/api/students/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(studentService).findById(999L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createStudentWithValidData() throws Exception {
        when(studentService.create(any(StudentUpdateTo.class))).thenReturn(studentReadTo);

        mockMvc.perform(withCsrf(post("/api/students"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentUpdateTo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Student"));

        verify(studentService).create(any(StudentUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createStudentWithInvalidData() throws Exception {
        StudentUpdateTo invalid = StudentUpdateTo.builder()
                .firstName("")
                .lastName("")
                .birthDate(null)
                .email("invalid-email")
                .build();

        mockMvc.perform(withCsrf(post("/api/students"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(studentService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void createStudentByNotManager() throws Exception {
        mockMvc.perform(withCsrf(post("/api/students"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentUpdateTo)))
                .andExpect(status().isForbidden());

        verify(studentService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void updateStudent() throws Exception {
        when(studentService.update(eq(1L), any(StudentUpdateTo.class))).thenReturn(studentReadTo);

        mockMvc.perform(withCsrf(put("/api/students/1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentUpdateTo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Student"));

        verify(studentService).update(eq(1L), any(StudentUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void updateStudentByNotManager() throws Exception {
        mockMvc.perform(withCsrf(put("/api/students/1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentUpdateTo)))
                .andExpect(status().isForbidden());

        verify(studentService, never()).update(anyLong(), any());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void deleteStudent() throws Exception {
        doNothing().when(studentService).delete(1L);

        mockMvc.perform(withCsrf(delete("/api/students/1")))
                .andExpect(status().isNoContent());

        verify(studentService).delete(1L);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void deleteStudentByNotManager() throws Exception {
        mockMvc.perform(withCsrf(delete("/api/students/1")))
                .andExpect(status().isForbidden());

        verify(studentService, never()).delete(anyLong());
    }

    @Test
    @WithMockUser(roles = {"MANAGER", "TEACHER"})
    void getStudentsByGroup() throws Exception {
        List<StudentReadTo> students = List.of(studentReadTo);
        when(studentService.findByGroupId(1L)).thenReturn(students);

        mockMvc.perform(get("/api/students/group/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Student"))
                .andExpect(jsonPath("$[0].lastName").value("Test"));

        verify(studentService).findByGroupId(1L);
    }

    @Test
    @WithMockUser(roles = {"MANAGER", "TEACHER"})
    void getStudentsByGroupWhenNoStudents() throws Exception {
        when(studentService.findByGroupId(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/students/group/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(studentService).findByGroupId(1L);
    }
}
