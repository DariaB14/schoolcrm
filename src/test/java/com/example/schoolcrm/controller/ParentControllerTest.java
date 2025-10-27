package com.example.schoolcrm.controller;

import com.example.schoolcrm.config.SecurityConfig;
import com.example.schoolcrm.dto.info.StudentInfoTo;
import com.example.schoolcrm.dto.readDTO.ParentReadTo;
import com.example.schoolcrm.dto.updateDTO.ParentUpdateTo;
import com.example.schoolcrm.exception.BusinessException;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.repositories.UserRepository;
import com.example.schoolcrm.service.ParentService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(controllers = ParentController.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@WithMockUser
@Import(SecurityConfig.class)
class ParentControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ParentService parentService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private ParentReadTo parentReadTo;
    private ParentUpdateTo parentUpdateTo;

    private MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder builder) {
        return builder.with(csrf());
    }

    @BeforeEach
    void setUp(){
        StudentInfoTo studentInfoTo = StudentInfoTo.builder()
                .id(1L)
                .firstName("Nick")
                .lastName("Green")
                .isChild(true)
                .build();

        parentReadTo=ParentReadTo.builder()
                .firstName("Maria")
                .lastName("Green")
                .email("maria@gmail.com")
                .phone("+1234567890")
                .children(List.of(studentInfoTo))
                .build();
        parentReadTo.setId(1L);

        parentUpdateTo=ParentUpdateTo.builder()
                .firstName("Maria")
                .lastName("Green")
                .email("maria_new@gmail.com")
                .phone("+1234567890")
                .build();
        parentUpdateTo.setId(1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getAllParentsByManager() throws Exception{
        Page<ParentReadTo> page = new PageImpl<>(List.of(parentReadTo));
        when(parentService.findAll(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/parents")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].firstName").value("Maria"))
                .andExpect(jsonPath("$.content[0].lastName").value("Green"));

        verify(parentService).findAll(0, 10);

    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void getAllParentsByNotManager() throws Exception {
        mockMvc.perform(get("/api/parents")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(parentService, never()).findAll(anyInt(), anyInt());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getParent() throws Exception {
        when(parentService.findById(1L)).thenReturn(parentReadTo);

        mockMvc.perform(get("/api/parents/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Maria"))
                .andExpect(jsonPath("$.lastName").value("Green"));

        verify(parentService).findById(1L);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void getParentByNotManager() throws Exception {
        mockMvc.perform(get("/api/parents/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(parentService, never()).findById(1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getParentWhenNotFound() throws Exception {
        when(parentService.findById(999L))
                .thenThrow(new EntityNotFoundException("Parent not found with id: 999"));

        mockMvc.perform(get("/api/parents/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Parent not found with id: 999"));

        verify(parentService).findById(999L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getParentByStudent() throws Exception{
        when(parentService.findByStudentId(1L)).thenReturn(parentReadTo);

        mockMvc.perform(get("/api/parents/student/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(parentService).findByStudentId(1L);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void getParentByStudentNotByManager() throws Exception{
        mockMvc.perform(get("/api/parents/student/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
        verify(parentService, never()).findByStudentId(1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createParentWithValidData() throws Exception{
        when(parentService.create(any(ParentUpdateTo.class))).thenReturn(parentReadTo);

        mockMvc.perform(withCsrf(post("/api/parents"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "firstName": "Maria",
                                "lastName": "Green",
                                "email": "maria_new@gmail.com",
                                "phone": "+1234567890"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        verify(parentService).create(any(ParentUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createParentWithInvalidData() throws Exception{
        mockMvc.perform(withCsrf(post("/api/parents"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "firstName": "",
                                "lastName": "",
                                "email": "hello@mail.ru",
                                "phone": ""
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(parentService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void createParentByNotManager() throws Exception{
        mockMvc.perform(withCsrf(post("/api/parents"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(parentUpdateTo)))
                .andExpect(status().isForbidden());

        verify(parentService, never()).create(any(ParentUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void updateParent() throws Exception{
        when(parentService.update(eq(1L), any(ParentUpdateTo.class))).thenReturn(parentReadTo);

        mockMvc.perform(withCsrf(put("/api/parents/1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "firstName": "Maria",
                                "lastName": "Green",
                                "email": "maria_new@gmail.com",
                                "phone": "+1234567890"
                            }
                            """))
                .andExpect(status().isOk());

        verify(parentService).update(eq(1L), any(ParentUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void updateParentByNotManager() throws Exception{
        mockMvc.perform(withCsrf(put("/api/parents/1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(parentUpdateTo)))
                .andExpect(status().isForbidden());

        verify(parentService, never()).update(anyLong(), any(ParentUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void deleteParent() throws Exception{
        doNothing().when(parentService).delete(1L);

        mockMvc.perform(withCsrf(delete("/api/parents/1")))
                .andExpect(status().isNoContent());

        verify(parentService).delete(1L);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void deleteParentByNotManager() throws Exception{
        mockMvc.perform(withCsrf(delete("/api/parents/1")))
                .andExpect(status().isForbidden());

        verify(parentService, never()).delete(anyLong());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void deleteWhenParentHasChildren() throws Exception {
        doThrow(new BusinessException("Cannot delete parent with associated students"))
                .when(parentService).delete(1L);

        mockMvc.perform(withCsrf(delete("/api/parents/1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot delete parent with associated students"));

        verify(parentService).delete(1L);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void addChildToParent() throws Exception {
        doNothing().when(parentService).addChildToParent(1L, 2L);

        mockMvc.perform(withCsrf(post("/api/parents/1/children/2")))
                .andExpect(status().isOk());

        verify(parentService).addChildToParent(1L, 2L);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void addChildToParentByNotManager() throws Exception {
        mockMvc.perform(withCsrf(post("/api/parents/1/children/2")))
                .andExpect(status().isForbidden());

        verify(parentService, never()).addChildToParent(anyLong(), anyLong());
    }
}
