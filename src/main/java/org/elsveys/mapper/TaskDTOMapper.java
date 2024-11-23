package org.elsveys.mapper;

import org.elsveys.document.TaskClarification;
import org.elsveys.document.TaskReport;
import org.elsveys.dto.TaskDTO;
import org.elsveys.entity.Assignment;
import org.elsveys.entity.Project;
import org.elsveys.entity.Task;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
public class TaskDTOMapper {
    public TaskDTO toTaskDTO(Task task, List<Assignment> assignments,
                             List<TaskReport> taskReports, List<TaskClarification> taskClarifications){
        TaskDTO newTask = new TaskDTO();
        newTask.setId(task.getId());
        newTask.setName(task.getName());
        newTask.setDescription(task.getDescription());
        newTask.setStatus(task.getStatusTask());
        newTask.setProjectId(task.getProject().getId());
        newTask.setDeleted(task.isDeleted());
        newTask.setDeadline(task.getDeadline());
        newTask.setAssignments(assignments);
        newTask.setReports(taskReports);
        newTask.setClarifications(taskClarifications);
        return newTask;
    }

    public Task toTask(TaskDTO taskDTO) {
        Task task = new Task();
        if(taskDTO.getId() != null) {
            task.setId(taskDTO.getId());
        }
        task.setName(taskDTO.getName());
        task.setDescription(taskDTO.getDescription());
        task.setStatusTask(taskDTO.getStatus());
        task.setDeleted(taskDTO.isDeleted());
        task.setDeadline(taskDTO.getDeadline());

        if(taskDTO.getProjectId() == null) {
            throw new RuntimeException("You can`t assign a task to non-existent project");
        }
        Project project = new Project();
        project.setId(taskDTO.getProjectId());
        task.setProject(project);

        return task;
    }

}
