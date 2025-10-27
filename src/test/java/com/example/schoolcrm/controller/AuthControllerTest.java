package com.example.schoolcrm.controller;


import com.example.schoolcrm.dto.RegisterRequest;
import com.example.schoolcrm.enums.UserRole;
import com.example.schoolcrm.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AuthControllerTest{
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private BindingResult bindingResult;

    @Mock
    private Model model;

    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authController = new AuthController(userRepository, passwordEncoder);
    }

    @Test
    void showRegistrationForm_ShouldAddUserAttributeAndReturnRegisterView() {
        String viewName = authController.showRegistrationForm(model);

        verify(model).addAttribute(eq("user"), any(RegisterRequest.class));
        assertThat(viewName).isEqualTo("register");
    }

    @Test
    void registerUser_ShouldReturnRegisterViewOnValidationErrors() {
        when(bindingResult.hasErrors()).thenReturn(true);
        RegisterRequest registerRequest = new RegisterRequest();

        String viewName = authController.registerUser(registerRequest, bindingResult, model);

        assertThat(viewName).isEqualTo("register");
        verifyNoInteractions(userRepository);
    }

    @Test
    void registerUser_ShouldReturnRegisterViewIfEmailExists() {
        when(bindingResult.hasErrors()).thenReturn(false);
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setEmail("test@example.com");

        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        String viewName = authController.registerUser(registerRequest, bindingResult, model);

        assertThat(viewName).isEqualTo("register");
        verify(model).addAttribute(eq("error"), anyString());
        verify(userRepository).existsByEmail("test@example.com");
    }

    @Test
    void registerUser_ShouldRegisterUserAndRedirectOnSuccess() {
        when(bindingResult.hasErrors()).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password");
        registerRequest.setRole(UserRole.MANAGER);

        when(passwordEncoder.encode("password")).thenReturn("encoded-password");

        String viewName = authController.registerUser(registerRequest, bindingResult, model);

        assertThat(viewName).isEqualTo("redirect:/login");
        verify(userRepository).save(argThat(user ->
                user.getEmail().equals("test@example.com") &&
                        user.getPassword().equals("encoded-password") &&
                        user.getRole() == UserRole.MANAGER &&
                        user.isActive()
        ));
        verify(model).addAttribute(eq("success"), anyString());
    }
}
