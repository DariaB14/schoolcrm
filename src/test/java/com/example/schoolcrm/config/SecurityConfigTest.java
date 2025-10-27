package com.example.schoolcrm.config;

import com.example.schoolcrm.entity.User;
import com.example.schoolcrm.enums.UserRole;
import com.example.schoolcrm.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SecurityConfig securityConfig;

    @Test
    void userDetailsService() {
        User user = User.builder()
                .email("test@gmail.com")
                .password("qwerty")
                .role(UserRole.TEACHER)
                .active(true)
                .build();

        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));

        UserDetails userDetails = securityConfig.userDetailsService().loadUserByUsername("test@gmail.com");

        assertThat(userDetails.getUsername()).isEqualTo("test@gmail.com");
        assertThat(userDetails.getPassword()).isEqualTo("qwerty");
        assertThat(userDetails.isEnabled()).isTrue();
        assertThat(userDetails.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .contains("ROLE_TEACHER");
    }

    @Test
    void userDetailsServiceWhenUserNotFound() {
        when(userRepository.findByEmail("unknown@gmail.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> securityConfig.userDetailsService().loadUserByUsername("unknown@gmail.com"));
    }

    @Test
    void userDetailsServiceWhenUserIsNotActive() {
        User user = User.builder()
                .email("inactive@gmail.com")
                .password("qwerty12")
                .role(UserRole.TEACHER)
                .active(false)
                .build();

        when(userRepository.findByEmail("inactive@gmail.com")).thenReturn(Optional.of(user));

        UserDetails userDetails = securityConfig.userDetailsService().loadUserByUsername("inactive@gmail.com");

        assertThat(userDetails.getUsername()).isEqualTo("inactive@gmail.com");
        assertThat(userDetails.isEnabled()).isFalse();
    }

    @Test
    void passwordEncoder() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();

        assertThat(encoder).isInstanceOf(BCryptPasswordEncoder.class);
    }

    @Test
    void passwordEncoder_ShouldEncodeAndMatchPassword() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        String rawPassword = "password123";

        String encoded = encoder.encode(rawPassword);

        assertThat(encoded).isNotEqualTo(rawPassword);
        assertThat(encoded).startsWith("$2a$");
        assertThat(encoder.matches(rawPassword, encoded)).isTrue();
        assertThat(encoder.matches("wrongPassword", encoded)).isFalse();
    }
  
}