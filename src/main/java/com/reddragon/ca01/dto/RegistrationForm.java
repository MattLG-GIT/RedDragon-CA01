
package com.reddragon.ca01.dto;

import jakarta.validation.constraints.*;

public class RegistrationForm {

    @NotBlank(message = "Please enter your name.")
    @Size(max = 100)
    private String fullName;

    @NotBlank(message = "Please enter your email.")
    @Email(message = "Please enter a valid email.")
    @Size(max = 255)
    private String email;

    @NotBlank(message = "Please enter a password.")
    @Size(min = 8, max = 72,
            message = "Password must contain 8 to 72 characters.")
    private String password;

    @NotBlank(message = "Please confirm your password.")
    private String confirmPassword;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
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

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
