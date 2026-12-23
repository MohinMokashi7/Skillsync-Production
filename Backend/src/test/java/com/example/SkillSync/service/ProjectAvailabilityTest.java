package com.example.SkillSync.service;

import com.example.SkillSync.dto.ApplicationRequestDto;
import com.example.SkillSync.model.*;
import com.example.SkillSync.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjectAvailabilityTest {
    private final UserRepository users = mock(UserRepository.class);
    private final ProjectPostRepository projects = mock(ProjectPostRepository.class);
    private final RequiredRoleRepository roles = mock(RequiredRoleRepository.class);
    private final ApplicationRepository applications = mock(ApplicationRepository.class);
    private final ApplicationService service = new ApplicationService(users, projects, roles, applications);
    private final ProjectPost project = new ProjectPost();
    private final ApplicationRequestDto request = new ApplicationRequestDto("Interested", 5L);
    private static final String EMAIL = "applicant@example.com";

    @BeforeEach
    void setUp() {
        User applicant = new User();
        applicant.setId(1L);
        User owner = new User();
        owner.setId(2L);
        project.setOwner(owner);
        project.setId(3L);
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(applicant));
        when(projects.findById(3L)).thenReturn(Optional.of(project));
    }

    @Test
    void closedProjectRejectsApplicationsWithoutSaving() {
        project.setStatus("CLOSED");
        RuntimeException error = assertThrows(RuntimeException.class,
                () -> service.applyToProject(EMAIL, 3L, request));
        assertEquals("This project is no longer accepting applications.", error.getMessage());
        verify(applications, never()).save(any(Application.class));
    }

    @Test
    void openProjectAcceptsPendingApplications() {
        project.setStatus("OPEN");
        RequiredRole role = new RequiredRole();
        role.setProjectPost(project);
        role.setRequiredSkills(Set.of("Java"));
        when(roles.findById(5L)).thenReturn(Optional.of(role));
        when(applications.save(any(Application.class))).thenAnswer(call -> call.getArgument(0));

        assertEquals("PENDING", service.applyToProject(EMAIL, 3L, request).getStatus());
        verify(applications).save(any(Application.class));
    }
}
