package com.learningapp.dto;

import com.learningapp.model.User;

public class UserDto {

    private Long id;
    private String username;
    private String email;
    private String name;

    public UserDto() {
    }

    public UserDto(Long id, String username, String email, String name) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.name = name;
    }

    /**
     * Builds the representation of a user.
     *
     * <p>The password is deliberately not carried, so a response can be sent without thinking
     * about the credential.
     */
    public static UserDto from(User user) {
        return new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getName());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
