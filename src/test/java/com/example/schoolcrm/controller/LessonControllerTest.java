package com.example.schoolcrm.controller;

import com.example.schoolcrm.config.SecurityConfig;
import com.example.schoolcrm.dto.readDTO.LessonReadTo;
import com.example.schoolcrm.dto.updateDTO.LessonUpdateTo;
import com.example.schoolcrm.enums.LessonStatus;
import com.example.schoolcrm.exception.AccessDeniedException;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.repositories.UserRepository;
import com.example.schoolcrm.service.LessonService;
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
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@WebMvcTest(controllers = LessonController.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(SecurityConfig.class)
@WithMockUser
class LessonControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LessonService lessonService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private LessonReadTo lessonReadTo;
    private LessonUpdateTo lessonUpdateTo;

    private MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder builder) {
        return builder.with(csrf());
    }

    @BeforeEach
    void setUp(){
        lessonReadTo = LessonReadTo.builder()
                .groupId(1L)
                .groupName("English For Younger")
                .lessonDate(LocalDate.now().plusDays(1))
                .lessonTime(LocalTime.of(14, 0))
                .durationMinutes(60)
                .status(LessonStatus.PLANNED)
                .teacherName("Nick Brown")
                .build();
        lessonReadTo.setId(1L);

        lessonUpdateTo = LessonUpdateTo.builder()
                .groupId(1L)
                .lessonDate(LocalDate.now().plusDays(2))
                .lessonTime(LocalTime.of(15, 0))
                .durationMinutes(90)
                .status(LessonStatus.CANCELLED)
                .build();
        lessonUpdateTo.setId(1L);
    }

    @Test
    @WithMockUser(roles="MANAGER")
    void getAllLessons() throws Exception{
        Page<LessonReadTo> page = new PageImpl<>(List.of(lessonReadTo));
        when(lessonService.findAll(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/lessons")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].groupName").value("English For Younger"));

        verify(lessonService).findAll(0, 10);
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllLessonsByUnauthorized() throws Exception {
        mockMvc.perform(get("/api/lessons")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(lessonService, never()).findAll(anyInt(), anyInt());
    }

    @Test
    @WithMockUser(roles="MANAGER")
    void getLesson() throws Exception{
        when(lessonService.findById(1L)).thenReturn(lessonReadTo);

        mockMvc.perform(get("/api/lessons/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.groupName").value("English For Younger"));

        verify(lessonService).findById(1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getLessonWhenNotFound() throws Exception {
        when(lessonService.findById(1L))
                .thenThrow(new EntityNotFoundException("Lesson not found with id: 1"));

        mockMvc.perform(get("/api/lessons/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Lesson not found with id: 1"));
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void getLessonWhenTeacherHasNotAccess() throws Exception {
        when(lessonService.findById(1L))
                .thenThrow(new AccessDeniedException("Access denied to this lesson"));

        mockMvc.perform(get("/api/lessons/1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Access denied to this lesson"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getLessonByAnathorizedUser() throws Exception {
        mockMvc.perform(get("/api/lessons/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(lessonService, never()).findById(anyLong());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getLessonsByGroup() throws Exception{
        when(lessonService.findByGroupId(1L)).thenReturn(List.of(lessonReadTo));

        mockMvc.perform(get("/api/lessons/group/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].groupName").value("English For Younger"));

        verify(lessonService).findByGroupId(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void getLessonsByGroupByUnauthorized() throws Exception{
        mockMvc.perform(get("/api/lessons/group/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(lessonService, never()).findByGroupId(anyLong());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getUpcomingLessons() throws Exception{
        when(lessonService.findUpcomingLessons()).thenReturn(List.of(lessonReadTo));

        mockMvc.perform(get("/api/lessons/upcoming"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].groupName").value("English For Younger"));

        verify(lessonService).findUpcomingLessons();
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createLessonWithValidData() throws Exception{
        when(lessonService.create(any(LessonUpdateTo.class))).thenReturn(lessonReadTo);

        mockMvc.perform(withCsrf(post("/api/lessons"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(lessonUpdateTo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        verify(lessonService).create(any(LessonUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createLessonWithInvalidData() throws Exception{
        LessonUpdateTo invalid = LessonUpdateTo.builder()
                .groupId(null)
                .lessonDate(null)
                .lessonTime(null)
                .durationMinutes(20)
                .status(null)
                .build();

        mockMvc.perform(withCsrf(post("/api/lessons"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(lessonService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void createLessonByNotManager() throws Exception{
        mockMvc.perform(withCsrf(post("/api/lessons"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(lessonUpdateTo)))
                .andExpect(status().isForbidden());

        verify(lessonService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void updateLesson() throws Exception{
        when(lessonService.update(eq(1L), any(LessonUpdateTo.class))).thenReturn(lessonReadTo);

        mockMvc.perform(withCsrf(put("/api/lessons/1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(lessonUpdateTo)))
                .andExpect(status().isOk());

        verify(lessonService).update(eq(1L), any(LessonUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void updateLessonByNotManager() throws Exception{
        mockMvc.perform(withCsrf(put("/api/lessons/1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(lessonUpdateTo)))
                .andExpect(status().isForbidden());

        verify(lessonService, never()).update(anyLong(), any());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void updateLessonStatus() throws Exception {
        when(lessonService.updateStatus(1L, LessonStatus.COMPLETED)).thenReturn(lessonReadTo);

        mockMvc.perform(withCsrf(patch("/api/lessons/1/status"))
                        .param("status", "COMPLETED"))
                .andExpect(status().isOk());

        verify(lessonService).updateStatus(1L, LessonStatus.COMPLETED);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void updateLessonStatusByNotManager() throws Exception {
        mockMvc.perform(withCsrf(patch("/api/lessons/1/status"))
                        .param("status", "COMPLETED"))
                .andExpect(status().isForbidden());

        verify(lessonService, never()).updateStatus(anyLong(), any());
    }


    @Test
    @WithMockUser(roles = "MANAGER")
    void deleteLesson() throws Exception {
        doNothing().when(lessonService).delete(1L);

        mockMvc.perform(withCsrf(delete("/api/lessons/1")))
                .andExpect(status().isNoContent());

        verify(lessonService).delete(1L);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void deleteLessonByNotManager() throws Exception {
        mockMvc.perform(withCsrf(delete("/api/lessons/1")))
                .andExpect(status().isForbidden());

        verify(lessonService, never()).delete(anyLong());
    }
}
