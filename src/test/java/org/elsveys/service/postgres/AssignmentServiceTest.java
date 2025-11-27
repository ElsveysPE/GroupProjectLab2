package org.elsveys.service.postgres;

import org.elsveys.entity.Assignment;
import org.elsveys.entity.Task;
import org.elsveys.entity.User;
import org.elsveys.repository.jpa.AssignmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityManager;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private AssignmentService assignmentService;

    private Assignment testAssignment;
    private User testUser;
    private Task testTask;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1);
        testUser.setUsername("testuser");

        testTask = new Task();
        testTask.setId(1);
        testTask.setName("Test Task");

        testAssignment = new Assignment();
        testAssignment.setId(1);
        testAssignment.setUser(testUser);
        testAssignment.setTask(testTask);
        testAssignment.setDeleted(false);
    }

    @Test
    void getAssignment_WhenExists_ShouldReturnAssignment() {
        when(assignmentRepository.findById(1)).thenReturn(Optional.of(testAssignment));

        Assignment result = assignmentService.getAssignment(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
    }

    @Test
    void getAssignment_WhenNotExists_ShouldThrowException() {
        when(assignmentRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> assignmentService.getAssignment(99));
    }

    @Test
    void getUserAssignments_ShouldReturnActiveAssignments() {
        when(assignmentRepository.findByTaskIdAndIsDeleted(1, false))
                .thenReturn(Arrays.asList(testAssignment));

        List<Assignment> result = assignmentService.getUserAssignments(1);

        assertEquals(1, result.size());
        assertFalse(result.get(0).isDeleted());
    }

    @Test
    void getAssignmentsOfUsers_ShouldReturnUserAssignments() {
        when(assignmentRepository.findByUserIdAndIsDeleted(1, false))
                .thenReturn(Arrays.asList(testAssignment));

        List<Assignment> result = assignmentService.getAssignmentsOfUsers(1);

        assertEquals(1, result.size());
        assertEquals("testuser", result.get(0).getUser().getUsername());
    }

    @Test
    void createAssignment_ShouldSaveAndReturn() {
        when(assignmentRepository.save(any(Assignment.class))).thenReturn(testAssignment);

        Assignment result = assignmentService.createAssignment(testAssignment);

        assertNotNull(result);
        verify(assignmentRepository, times(1)).save(testAssignment);
    }

    @Test
    void updateAssignment_ShouldSaveAndReturn() {
        when(assignmentRepository.save(any(Assignment.class))).thenReturn(testAssignment);

        Assignment result = assignmentService.updateAssignment(testAssignment);

        assertNotNull(result);
        verify(assignmentRepository, times(1)).save(testAssignment);
    }

    @Test
    void getAllAssignments_ShouldReturnAll() {
        when(assignmentRepository.findAll()).thenReturn(Arrays.asList(testAssignment));

        List<Assignment> result = assignmentService.getAllAssignments();

        assertEquals(1, result.size());
    }
}
