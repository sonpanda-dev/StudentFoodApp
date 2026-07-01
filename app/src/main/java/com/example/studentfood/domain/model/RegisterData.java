package com.example.studentfood.domain.model;

import java.io.Serializable;

public class RegisterData implements Serializable {
    private String fullName;
    private String username;
    private String email;
    private String phone;
    private String password;
    private User.Role role;
    private String university;
    private String license;

    public RegisterData() {
    }

    // Getters and Setters
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public User.Role getRole() { return role; }
    public void setRole(User.Role role) { this.role = role; }

    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }

    public String getLicense() { return license; }
    public void setLicense(String license) { this.license = license; }
}
