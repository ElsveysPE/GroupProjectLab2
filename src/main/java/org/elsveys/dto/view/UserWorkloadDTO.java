package org.elsveys.dto.view;

public class UserWorkloadDTO {
    private String username;
    private String specialization;
    private String taskName;
    public UserWorkloadDTO(String username, String specialization, String taskName) {
        this.username = username;
        this.specialization = specialization;
        this.taskName = taskName;
    }
    public String getUsername() {
        return username;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getTaskName() {
        return taskName;
    }
}
