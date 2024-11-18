package org.elsveys.dto.view;

public class ActiveTaskDTO {
    private String taskName;
    private String description;
    private String status;
    private String projectName;

    public ActiveTaskDTO(String taskName, String description, String status, String projectName){
        this.taskName = taskName;
        this.description = description;
        this.status = status;
        this.projectName = projectName;
    }


    public String getTaskName() {
        return taskName;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getProjectName() {
        return projectName;
    }
}
