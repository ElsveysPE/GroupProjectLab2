package org.elsveys.service.postgres;

import org.elsveys.entity.Task;
import org.elsveys.entity.Project;
import org.elsveys.enums.StatusTask;
import org.elsveys.enums.StatusProject;
import org.elsveys.repository.jpa.TaskRepository;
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
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private TaskService taskService;

    private Task testTask;
    private Project testProject;

    @BeforeEach
    void setUp() {
        testProject = new Project();
        testProject.setId(1);
        testProject.setName("Test Project");
        testProject.setStatusProject(StatusProject.ACTIVE);
        testProject.setDeadline(LocalDate.now().plusMonths(2));

        testTask = new Task();
        testTask.setId(1);
        testTask.setName("Test Task");
        testTask.setDescription("Task Description");
        testTask.setStatusTask(StatusTask.TO_DO);
        testTask.setDeadline(LocalDate.now().plusWeeks(1));
        testTask.setProject(testProject);
        testTask.setDeleted(false);
    }

    @Test
    void getAllTasks_ShouldReturnAllTasks() {
        Task task2 = new Task();
        task2.setId(2);
        task2.setName("Task 2");
        when(taskRepository.findAll()).thenReturn(Arrays.asList(testTask, task2));

        List<Task> result = taskService.getAllTasks();

        assertEquals(2, result.size());
        verify(taskRepository, times(1)).findAll();
    }

    @Test
    void getTask_WhenExists_ShouldReturnTask() {
        when(taskRepository.findById(1)).thenReturn(Optional.of(testTask));

        Task result = taskService.getTask(1);

        assertNotNull(result);
        assertEquals("Test Task", result.getName());
    }

    @Test
    void getTask_WhenNotExists_ShouldThrowException() {
        when(taskRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> taskService.getTask(99));
    }

    @Test
    void createTask_ShouldSaveAndReturnTask() {
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        Task result = taskService.createTask(testTask);

        assertNotNull(result);
        assertEquals("Test Task", result.getName());
        verify(taskRepository, times(1)).save(testTask);
    }

    @Test
    void updateTask_ShouldSaveAndReturnTask() {
        testTask.setName("Updated Task");
        testTask.setStatusTask(StatusTask.IN_PROGRESS);
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        Task result = taskService.updateTask(testTask);

        assertNotNull(result);
        assertEquals("Updated Task", result.getName());
        assertEquals(StatusTask.IN_PROGRESS, result.getStatusTask());
        verify(taskRepository, times(1)).save(testTask);
    }

    @Test
    void getAllProjectTasks_ShouldReturnProjectTasks() {
        when(taskRepository.findTasksByProjectId(1)).thenReturn(Arrays.asList(testTask));

        List<Task> result = taskService.getAllProjectTasks(1);

        assertEquals(1, result.size());
        assertEquals("Test Project", result.get(0).getProject().getName());
    }

    @Test
    void taskStatusTransition_ToDoToInProgress() {
        testTask.setStatusTask(StatusTask.TO_DO);
        testTask.setStatusTask(StatusTask.IN_PROGRESS);

        assertEquals(StatusTask.IN_PROGRESS, testTask.getStatusTask());
    }

    @Test
    void taskStatusTransition_InProgressToDone() {
        testTask.setStatusTask(StatusTask.IN_PROGRESS);
        testTask.setStatusTask(StatusTask.DONE);

        assertEquals(StatusTask.DONE, testTask.getStatusTask());
    }
}
