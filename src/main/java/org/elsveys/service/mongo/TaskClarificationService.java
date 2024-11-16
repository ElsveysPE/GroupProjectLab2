package org.elsveys.service.mongo;

import org.elsveys.document.TaskClarification;
import org.elsveys.document.TaskReport;
import org.elsveys.repository.mongo.TaskClarificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskClarificationService {
    private final TaskClarificationRepository taskClarificationRepository;

    public TaskClarificationService(TaskClarificationRepository taskClarificationRepository) {
        this.taskClarificationRepository = taskClarificationRepository;
    }

    public List<TaskClarification> getTaskClarifications(Integer taskId) {
        return taskClarificationRepository.findByTaskId(taskId);
    }

    public List<TaskClarification> getTaskClarificationsByText(String text) {
        return taskClarificationRepository.searchByText(text);
    }

    public TaskClarification createTaskClarification(TaskClarification taskClarification) {
        return taskClarificationRepository.save(taskClarification);
    }

    public TaskClarification updateTaskClarification(TaskClarification taskClarification) {
        return taskClarificationRepository.save(taskClarification);
    }

}
