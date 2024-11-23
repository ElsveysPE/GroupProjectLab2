package org.elsveys.dto;

import org.elsveys.document.TaskClarification;
import org.elsveys.document.TaskReport;
import org.elsveys.entity.Assignment;
import org.elsveys.enums.StatusTask;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDate;
import java.util.List;

public class TaskDTO {
    private Integer id;
    private String name;
    private String description;
    private StatusTask status;
    private Integer projectId;
    private LocalDate deadline;
    private boolean deleted;
    private List<Assignment> assignments;
    private List<TaskReport> reports;
    private List<TaskClarification> clarifications;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public StatusTask getStatus() {
        return status;
    }

    public void setStatus(StatusTask status) {
        this.status = status;
    }

    public Integer getProjectId() {
        return projectId;
    }

    public void setProjectId(Integer projectId) {
        this.projectId = projectId;
    }

    public List<Assignment> getAssignments() {
        return assignments;
    }

    public void setAssignments(List<Assignment> assignments) {
        this.assignments = assignments;
    }

    public void deleteAssignment(Assignment assignment) {
        assignments.remove(assignment);
    }

    public void addAssignment(Assignment assignment) {
        assignments.add(assignment);
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public List<TaskReport> getReports() {
        return reports;
    }
    public void addReport(TaskReport report){
        reports.add(report);
    }
    public void removeReport(TaskReport report){
        reports.remove(report);
    }

    public void setReports(List<TaskReport> reports) {
        this.reports = reports;
    }

    public List<TaskClarification> getClarifications() {
        return clarifications;
    }
    public void addClarification(TaskClarification clarification){
       clarifications.add(clarification);
    }
    public void removeClarification(TaskClarification clarification){
        clarifications.remove(clarification);
    }

    public void setClarifications(List<TaskClarification> clarifications) {
        this.clarifications = clarifications;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }
}
