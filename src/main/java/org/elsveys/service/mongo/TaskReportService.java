package org.elsveys.service.mongo;

import org.elsveys.document.TaskReport;
import org.elsveys.repository.mongo.TaskReportRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskReportService {
    private final TaskReportRepository taskReportRepository;
    public TaskReportService(TaskReportRepository taskReportRepository){
        this.taskReportRepository=taskReportRepository;
    }
    public TaskReport createTaskReport(TaskReport taskReport){
        return taskReportRepository.save(taskReport);
    }
    public List<TaskReport> getTaskReports(Integer taskId){
        return taskReportRepository.findByTaskId(taskId);
    }
    public List<TaskReport> getTaskReportsByText(String text){
        return taskReportRepository.searchByText(text);
    }
}
