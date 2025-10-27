package com.example.schoolcrm.controller;

import com.example.schoolcrm.config.SecurityConfig;
import com.example.schoolcrm.dto.info.StudentInfoTo;
import com.example.schoolcrm.dto.info.TeacherInfoTo;
import com.example.schoolcrm.dto.readDTO.GroupReadTo;
import com.example.schoolcrm.dto.updateDTO.GroupUpdateTo;
import com.example.schoolcrm.enums.Language;
import com.example.schoolcrm.exception.BusinessException;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.repositories.UserRepository;
import com.example.schoolcrm.service.GroupService;
import com.example.schoolcrm.service.SecurityService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(controllers = GroupController.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(SecurityConfig.class)
@WithMockUser
//@SpringBootTest
//@AutoConfigureMockMvc
//@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class GroupControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GroupService groupService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private GroupReadTo groupReadTo;
    private GroupUpdateTo groupUpdateTo;

    private MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder builder) {
        return builder.with(csrf());
    }

    @BeforeEach
    void setUp() {
        TeacherInfoTo teacherInfoTo = TeacherInfoTo.builder()
                .id(1L)
                .firstName("John")
                .lastName("Brown")
                .build();

        StudentInfoTo studentInfoTo = StudentInfoTo.builder()
                .id(1L)
                .firstName("Nick")
                .lastName("Smith")
                .build();

        groupReadTo = GroupReadTo.builder()
                .name("Easy English")
                .language(Language.ENGLISH)
                .teacherId(1L)
                .teacher(teacherInfoTo)
                .active(true)
                .schedule(Collections.emptyList())
                .students(List.of(studentInfoTo))
                .build();
        groupReadTo.setId(1L);

        groupUpdateTo = GroupUpdateTo.builder()
                .name("Easy English for Adult")
                .language(Language.ENGLISH)
                .teacherId(1L)
                .build();
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getAllGroups() throws Exception {
        Page<GroupReadTo> page = new PageImpl<>(List.of(groupReadTo));
        when(groupService.findAll(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/groups")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Easy English"))
                .andExpect(jsonPath("$.content[0].language").value("ENGLISH"))
                .andExpect(jsonPath("$.content[0].teacherId").value(1));

        verify(groupService).findAll(0, 10);
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllGroupsWithUnauthorizedUser() throws Exception {
        mockMvc.perform(get("/api/groups")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(groupService, never()).findAll(anyInt(), anyInt());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getGroup() throws Exception {
        when(groupService.findById(1L)).thenReturn(groupReadTo);

        mockMvc.perform(get("/api/groups/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Easy English"))
                .andExpect(jsonPath("$.language").value("ENGLISH"))
                .andExpect(jsonPath("$.teacherId").value(1));

        verify(groupService).findById(1L);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void getGroupByTeacher() throws Exception {
        when(groupService.findById(1L)).thenReturn(groupReadTo);

        mockMvc.perform(get("/api/groups/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Easy English"))
                .andExpect(jsonPath("$.language").value("ENGLISH"))
                .andExpect(jsonPath("$.teacherId").value(1));

        verify(groupService).findById(1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getGroupWhenGroupNotFound() throws Exception {
        when(groupService.findById(1L))
                .thenThrow(new EntityNotFoundException("Group not found with id: 1"));

        mockMvc.perform(get("/api/groups/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Group not found with id: 1"));

        verify(groupService).findById(1L);
    }


    @Test
    @WithMockUser(roles = "MANAGER")
    void createGroupWithValidData() throws Exception {
        GroupUpdateTo createRequest = GroupUpdateTo.builder()
                .name("Advanced English")
                .language(Language.ENGLISH)
                .teacherId(1L)
                .build();

        GroupReadTo createdGroup = GroupReadTo.builder()
                .name("Advanced English")
                .language(Language.ENGLISH)
                .teacherId(1L)
                .active(true)
                .schedule(Collections.emptyList())
                .students(Collections.emptyList())
                .build();
        createdGroup.setId(2L);

        when(groupService.create(any(GroupUpdateTo.class))).thenReturn(createdGroup);

        mockMvc.perform(post("/api/groups")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Advanced English"));

        verify(groupService).create(any(GroupUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createGroupWithInvalidData() throws Exception {
        GroupUpdateTo invalidRequest = GroupUpdateTo.builder()
                .name("")
                .language(null)
                .teacherId(null)
                .build();

        mockMvc.perform(post("/api/groups")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        verify(groupService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void createGroupByNotManager() throws Exception {
        GroupUpdateTo createRequest = GroupUpdateTo.builder()
                .name("Test Group")
                .language(Language.ENGLISH)
                .teacherId(1L)
                .build();

        mockMvc.perform(post("/api/groups")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isForbidden());

        verify(groupService, never()).create(any(GroupUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void addStudentToGroup() throws Exception {
        doNothing().when(groupService).addStudentToGroup(1L, 1L);

        mockMvc.perform(post("/api/groups/1/students/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(groupService).addStudentToGroup(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void addStudentToGroupWhenGroupNotFound() throws Exception {
        doThrow(new EntityNotFoundException("Group not found with id: 1"))
                .when(groupService).addStudentToGroup(1L, 1L);

        mockMvc.perform(post("/api/groups/1/students/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Group not found with id: 1"));

        verify(groupService).addStudentToGroup(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void addStudentToGroupWhenStudentIsInGroup() throws Exception {
        doThrow(new BusinessException("Student already in group"))
                .when(groupService).addStudentToGroup(1L, 1L);

        mockMvc.perform(post("/api/groups/1/students/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BUSINESS_ERROR"))
                .andExpect(jsonPath("$.message").value("Student already in group"));

        verify(groupService).addStudentToGroup(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void addStudentToGroupByNotManager() throws Exception {
        mockMvc.perform(post("/api/groups/1/students/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(groupService, never()).addStudentToGroup(anyLong(), anyLong());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void removeStudentFromGroup() throws Exception {
        doNothing().when(groupService).removeStudentFromGroup(1L, 1L);

        mockMvc.perform(delete("/api/groups/1/students/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(groupService).removeStudentFromGroup(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void removeStudentFromGroupWhenGroupNotFound() throws Exception {
        doThrow(new EntityNotFoundException("Group not found with id: 1"))
                .when(groupService).removeStudentFromGroup(1L, 1L);

        mockMvc.perform(delete("/api/groups/1/students/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Group not found with id: 1"));

        verify(groupService).removeStudentFromGroup(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void removeStudentFromGroupWhenStudentIsNotInGroup() throws Exception {
        doThrow(new BusinessException("Student is not in this group"))
                .when(groupService).removeStudentFromGroup(1L, 1L);

        mockMvc.perform(delete("/api/groups/1/students/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BUSINESS_ERROR"))
                .andExpect(jsonPath("$.message").value("Student is not in this group"));

        verify(groupService).removeStudentFromGroup(1L, 1L);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void removeStudentFromGroupByNotManager() throws Exception {
        mockMvc.perform(delete("/api/groups/1/students/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(groupService, never()).removeStudentFromGroup(anyLong(), anyLong());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createGroupWithBlankName() throws Exception {
        GroupUpdateTo invalidRequest = GroupUpdateTo.builder()
                .name(" ")
                .language(Language.ENGLISH)
                .teacherId(1L)
                .build();

        mockMvc.perform(post("/api/groups")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createGroupWithoutTeacher() throws Exception {
        GroupUpdateTo invalidRequest = GroupUpdateTo.builder()
                .name("Test Group")
                .language(Language.ENGLISH)
                .teacherId(null)
                .build();

        mockMvc.perform(post("/api/groups")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}