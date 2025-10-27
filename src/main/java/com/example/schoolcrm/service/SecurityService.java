package com.example.schoolcrm.service;

import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.entity.User;
import com.example.schoolcrm.exception.EntityNotFoundException;
import com.example.schoolcrm.repositories.TeacherRepository;
import com.example.schoolcrm.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SecurityService {
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;

    public boolean isManager() {
        return hasRole("MANAGER");
    }

    public boolean isTeacher() {
        return hasRole("TEACHER");
    }

    private boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null &&
                authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    public String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : null;
    }

    public Optional<User> getCurrentUser() {
        String email = getCurrentUserEmail();
        return email != null ? userRepository.findByEmail(email) : Optional.empty();
    }

    public Teacher getCurrentTeacher() {
        String email = getCurrentUserEmail();
        return teacherRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found for email: " + email));
    }
}
