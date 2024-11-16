package org.elsveys.service.postgres;

import jakarta.persistence.EntityManager;
import org.elsveys.dto.view.ActiveTaskDTO;
import org.elsveys.dto.view.ActiveUserDTO;
import org.elsveys.entity.Task;
import org.elsveys.repository.jpa.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TaskService {
    private final TaskRepository taskRepository;
    private final EntityManager entityManager;

    public TaskService(TaskRepository taskRepository, EntityManager entityManager){
        this.taskRepository = taskRepository;
        this.entityManager = entityManager;
    }

    public Task getTask(Integer id){
        return taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));
    }

    public Task createTask(Task task){
        return taskRepository.save(task);
    }

    public Task updateTask(Task task){
        return taskRepository.save(task);
    }

    public void softDeleteTask(Integer id){
        entityManager.createNativeQuery("CALL soft_delete_task(:id)")
                .setParameter("id", id)
                .executeUpdate();
    }

    public void restoreTask(Integer id){
        entityManager.createNativeQuery("CALL restore_task(:id)")
                .setParameter("id", id)
                .executeUpdate();
    }

    public List<Task> getAllTasks(){
        return taskRepository.findAll();
    }

    public List<Task> getAllProjectTasks(Integer projectId) {
        return taskRepository.findTasksByProjectId(projectId);
    }
    public List<ActiveTaskDTO> getAllActiveTasks(){
        List<Object[]> rows = entityManager
                .createNativeQuery("SELECT task_name, description, status, project_name FROM active_tasks;")
                .getResultList();
        return rows.stream()
                .map(row -> new ActiveTaskDTO(
                        (String) row[0],
                        (String) row[1],
                        (String) row[2],
                        (String) row[3]
                )).collect(Collectors.toList());
    }
}
