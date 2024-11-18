package org.elsveys.dto.view;

public class ActiveUserDTO {
    private String username;
    private String email;
    private String role;
    private String specialization;

    public ActiveUserDTO(String username, String email, String role, String specialization) {
        this.username = username;
        this.email = email;
        this.role = role;
        this.specialization = specialization;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getSpecialization() {
        return specialization;
    }
}
