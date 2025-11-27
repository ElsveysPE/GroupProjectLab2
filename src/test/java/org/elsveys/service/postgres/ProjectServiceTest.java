package org.elsveys.service.postgres;

import org.elsveys.entity.Project;
import org.elsveys.entity.User;
import org.elsveys.enums.StatusProject;
import org.elsveys.enums.UserRole;
import org.elsveys.repository.jpa.ProjectRepository;
import org.elsveys.repository.jpa.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private ProjectService projectService;

    private Project testProject;
    private User teamLead;

    @BeforeEach
    void setUp() {
        teamLead = new User();
        teamLead.setId(1);
        teamLead.setUsername("teamlead");
        teamLead.setUserRole(UserRole.TEAMLEAD);

        testProject = new Project();
        testProject.setId(1);
        testProject.setName("Test Project");
        testProject.setDescription("Test Description");
        testProject.setStatusProject(StatusProject.ACTIVE);
        testProject.setDeadline(LocalDate.now().plusMonths(1));
        testProject.setTeamlead(teamLead);
        testProject.setDeleted(false);
    }

    @Test
    void getAllProjects_ShouldReturnAllProjects() {
        Project project2 = new Project();
        project2.setId(2);
        project2.setName("Project 2");
        when(projectRepository.findAll()).thenReturn(Arrays.asList(testProject, project2));

        List<Project> result = projectService.getAllProjects();

        assertEquals(2, result.size());
        verify(projectRepository, times(1)).findAll();
    }

    @Test
    void getProject_WhenExists_ShouldReturnProject() {
        when(projectRepository.findById(1)).thenReturn(Optional.of(testProject));

        Project result = projectService.getProject(1);

        assertNotNull(result);
        assertEquals("Test Project", result.getName());
    }

    @Test
    void getProject_WhenNotExists_ShouldThrowException() {
        when(projectRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> projectService.getProject(99));
    }

    @Test
    void createProject_ShouldSaveAndReturnProject() {
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        Project result = projectService.createProject(testProject);

        assertNotNull(result);
        assertEquals("Test Project", result.getName());
        verify(projectRepository, times(1)).save(testProject);
    }

    @Test
    void updateProject_ShouldSaveAndReturnProject() {
        testProject.setName("Updated Name");
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        Project result = projectService.updateProject(testProject);

        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        verify(projectRepository, times(1)).save(testProject);
    }

    @Test
    void getAllMyProjects_ShouldReturnTeamleadProjects() {
        when(projectRepository.findByTeamleadId(1)).thenReturn(Arrays.asList(testProject));

        List<Project> result = projectService.getAllMyProjects(1);

        assertEquals(1, result.size());
        assertEquals("teamlead", result.get(0).getTeamlead().getUsername());
    }

    @Test
    void getUserIdByUsername_ShouldReturnUserId() {
        when(userRepository.findIdByUsername("teamlead")).thenReturn(1);

        Integer result = projectService.getUserIdByUsername("teamlead");

        assertEquals(1, result);
    }
}
