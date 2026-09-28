package com.learningapp.dto;

import com.learningapp.model.User;

public class CurrentUserResponse {
    private final Long id;
    private final String username;
    private final String name;
    private final String email;
    private final String mobile;
    private final String role;

    public CurrentUserResponse(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.name = user.getName();
        this.email = user.getEmail();
        this.mobile = user.getMobileNumber();
        this.role = user.getRole() == null ? "USER" : user.getRole().name();
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getMobile() { return mobile; }
    public String getRole() { return role; }
}