package com.example.schoolcrm.controller;

import com.example.schoolcrm.config.SecurityConfig;
import com.example.schoolcrm.dto.readDTO.PaymentReadTo;
import com.example.schoolcrm.dto.updateDTO.PaymentUpdateTo;
import com.example.schoolcrm.enums.PaymentStatus;
import com.example.schoolcrm.enums.PaymentType;
import com.example.schoolcrm.repositories.UserRepository;
import com.example.schoolcrm.service.PaymentService;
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

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(controllers = PaymentController.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(SecurityConfig.class)
@WithMockUser
class PaymentControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentService paymentService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private PaymentReadTo paymentReadTo;
    private PaymentUpdateTo paymentUpdateTo;

    private MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder builder) {
        return builder.with(csrf());
    }

    @BeforeEach
    void setUp(){
        paymentReadTo = PaymentReadTo.builder()
                .amount(new BigDecimal("100.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .description("Test payment")
                .studentId(1L)
                .groupId(1L)
                .period("2025-01")
                .build();
        paymentReadTo.setId(1L);

        paymentUpdateTo = PaymentUpdateTo.builder()
                .amount(new BigDecimal("100.00"))
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.COMPLETED)
                .description("Test payment")
                .studentId(1L)
                .groupId(1L)
                .period("2025-01")
                .build();
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getAllPayments() throws Exception{
        Page<PaymentReadTo> page = new PageImpl<>(List.of(paymentReadTo));
        when(paymentService.findAll(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/payments")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].description").value("Test payment"));

        verify(paymentService).findAll(0, 10);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void getAllPaymentsByNotManager() throws Exception {
        mockMvc.perform(get("/api/payments")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(paymentService, never()).findAll(anyInt(), anyInt());
    }

    @Test
    @WithMockUser(roles="MANAGER")
    void getPayment() throws Exception{
        when(paymentService.findById(1L)).thenReturn(paymentReadTo);

        mockMvc.perform(get("/api/payments/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("Test payment"));

        verify(paymentService).findById(1L);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void getPaymentByNotManager() throws Exception {
        mockMvc.perform(get("/api/payments/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(paymentService, never()).findById(anyLong());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getPaymentsByStudent() throws Exception{
        when(paymentService.findByStudentId(1L)).thenReturn(List.of(paymentReadTo));

        mockMvc.perform(get("/api/payments/student/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].description").value("Test payment"));

        verify(paymentService).findByStudentId(1L);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void getPaymentsByStudentByMotManager() throws Exception{
        mockMvc.perform(get("/api/payments/student/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(paymentService, never()).findByStudentId(anyLong());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getPaymentsByPeriod() throws Exception{
        when(paymentService.findByPeriod("2025-01")).thenReturn(List.of(paymentReadTo));

        mockMvc.perform(get("/api/payments/period/2025-01")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].description").value("Test payment"));

        verify(paymentService).findByPeriod("2025-01");
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void getPaymentsByPeriodByMotManager() throws Exception{
        mockMvc.perform(get("/api/payments/period/2025-01")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(paymentService, never()).findByPeriod(anyString());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getRevenueForPeriod() throws Exception{
        BigDecimal revenue = new BigDecimal("1500.00");
        when(paymentService.getRevenueForPeriod("2025-01")).thenReturn(revenue);

        mockMvc.perform(get("/api/payments/revenue/2025-01")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(1500.0));

        verify(paymentService).getRevenueForPeriod("2025-01");
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void getRevenueForPeriodByMotManager() throws Exception{
        mockMvc.perform(get("/api/payments/revenue/2025-01")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(paymentService, never()).getRevenueForPeriod(anyString());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createPaymentWithValidData() throws Exception{
        when(paymentService.create(any(PaymentUpdateTo.class))).thenReturn(paymentReadTo);

        mockMvc.perform(withCsrf(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON))
                        .content(objectMapper.writeValueAsString(paymentUpdateTo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        verify(paymentService).create(any(PaymentUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createPaymentWithInvalidData() throws Exception{
        PaymentUpdateTo invalid=PaymentUpdateTo.builder()
                .amount(null)
                .paymentType(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .description("Test payment")
                .studentId(1L)
                .groupId(1L)
                .period("2025-01-15")
                .build();

        mockMvc.perform(withCsrf(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON))
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(paymentService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void createPaymentByMotManager() throws Exception{
        mockMvc.perform(withCsrf(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON))
                        .content(objectMapper.writeValueAsString(paymentUpdateTo)))
                .andExpect(status().isForbidden());

        verify(paymentService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void updatePayment() throws Exception{
        when(paymentService.update(eq(1L), any(PaymentUpdateTo.class))).thenReturn(paymentReadTo);

        mockMvc.perform(withCsrf(put("/api/payments/1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentUpdateTo)))
                .andExpect(status().isOk());

        verify(paymentService).update(eq(1L), any(PaymentUpdateTo.class));
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void updatePaymentByNotManager() throws Exception{
        mockMvc.perform(withCsrf(put("/api/payments/1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentUpdateTo)))
                .andExpect(status().isForbidden());

        verify(paymentService, never()).update(anyLong(), any());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void updatePaymentStatus() throws Exception {
        when(paymentService.updateStatus(1L, PaymentStatus.COMPLETED)).thenReturn(paymentReadTo);

        mockMvc.perform(withCsrf(patch("/api/payments/1/status"))
                        .param("status", "COMPLETED"))
                .andExpect(status().isOk());

        verify(paymentService).updateStatus(1L, PaymentStatus.COMPLETED);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void updatePaymentStatusByNotManager() throws Exception {
        mockMvc.perform(withCsrf(patch("/api/payments/1/status"))
                        .param("status", "COMPLETED"))
                .andExpect(status().isForbidden());

        verify(paymentService, never()).updateStatus(anyLong(), any());
    }
}
