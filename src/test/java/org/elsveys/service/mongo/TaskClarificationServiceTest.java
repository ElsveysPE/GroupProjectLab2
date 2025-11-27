package org.elsveys.service.mongo;

import org.elsveys.document.TaskClarification;
import org.elsveys.repository.mongo.TaskClarificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskClarificationServiceTest {

    @Mock
    private TaskClarificationRepository taskClarificationRepository;

    @InjectMocks
    private TaskClarificationService taskClarificationService;

    private TaskClarification testClarification;

    @BeforeEach
    void setUp() {
        testClarification = new TaskClarification();
        testClarification.setId("clarification-123");
        testClarification.setTaskId(1);
        testClarification.setTeamLeadId(2);
        testClarification.setTitle("Test Clarification");
        testClarification.setClarificationText("This is clarification text");
        testClarification.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void getTaskClarifications_ShouldReturnList() {
        when(taskClarificationRepository.findByTaskId(1)).thenReturn(Arrays.asList(testClarification));

        List<TaskClarification> result = taskClarificationService.getTaskClarifications(1);

        assertEquals(1, result.size());
        assertEquals("Test Clarification", result.get(0).getTitle());
    }

    @Test
    void getTaskClarifications_WhenNone_ShouldReturnEmptyList() {
        when(taskClarificationRepository.findByTaskId(99)).thenReturn(Arrays.asList());

        List<TaskClarification> result = taskClarificationService.getTaskClarifications(99);

        assertTrue(result.isEmpty());
    }

    @Test
    void createTaskClarification_ShouldSaveAndReturn() {
        when(taskClarificationRepository.save(any(TaskClarification.class))).thenReturn(testClarification);

        TaskClarification result = taskClarificationService.createTaskClarification(testClarification);

        assertNotNull(result);
        assertEquals("Test Clarification", result.getTitle());
        verify(taskClarificationRepository, times(1)).save(testClarification);
    }

    @Test
    void updateTaskClarification_ShouldSaveAndReturn() {
        testClarification.setTitle("Updated Title");
        when(taskClarificationRepository.save(any(TaskClarification.class))).thenReturn(testClarification);

        TaskClarification result = taskClarificationService.updateTaskClarification(testClarification);

        assertNotNull(result);
        assertEquals("Updated Title", result.getTitle());
    }

    @Test
    void getTaskClarificationsByText_ShouldReturnMatches() {
        when(taskClarificationRepository.searchByText("test")).thenReturn(Arrays.asList(testClarification));

        List<TaskClarification> result = taskClarificationService.getTaskClarificationsByText("test");

        assertEquals(1, result.size());
    }
}
