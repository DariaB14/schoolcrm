package com.example.schoolcrm.service;

import com.example.schoolcrm.entity.Group;
import com.example.schoolcrm.entity.Lesson;
import com.example.schoolcrm.entity.Payment;
import com.example.schoolcrm.entity.Teacher;
import com.example.schoolcrm.exception.AccessDeniedException;

public abstract class BaseSecurityService {
    protected final SecurityService securityService;

    protected BaseSecurityService(SecurityService securityService) {
        this.securityService = securityService;
    }
    protected void checkManagerAccess() {
        if (!securityService.isManager()) {
            throw new AccessDeniedException("Only managers can perform this action");
        }
    }

    protected void checkTeacherAccess(Group group) {
        if (securityService.isTeacher()) {
            Teacher currentTeacher = securityService.getCurrentTeacher();
            if (group.getTeacher() == null || !group.getTeacher().getId().equals(currentTeacher.getId())) {
                throw new AccessDeniedException("Access denied to this group");
            }
        }
    }

    protected void checkTeacherAccess(Lesson lesson) {
        if (securityService.isTeacher()) {
            Teacher currentTeacher = securityService.getCurrentTeacher();
            if (lesson.getGroup() == null || lesson.getGroup().getTeacher() == null ||
                    !lesson.getGroup().getTeacher().getId().equals(currentTeacher.getId())) {
                throw new AccessDeniedException("Access denied to this lesson");
            }
        }
    }

    protected void checkTeacherAccess(Payment payment) {
        if (securityService.isTeacher()) {
            Teacher currentTeacher = securityService.getCurrentTeacher();
            if (payment.getGroup() == null || payment.getGroup().getTeacher() == null ||
                    !payment.getGroup().getTeacher().getId().equals(currentTeacher.getId())) {
                throw new AccessDeniedException("Access denied to this payment");
            }
        }
    }
}
