package com.actions.inventory.dto;

import com.actions.inventory.enums.Role;
import jakarta.validation.constraints.*;

public class AdminCreateUserRequest {

    @NotBlank @Size(min = 8, max = 50)
    private String username;

    @NotBlank @Email @Pattern(regexp = "^(?=.*@)(?=.*_).*$")
    private String email;

    @NotBlank @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,12}$")
    private String password;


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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

}