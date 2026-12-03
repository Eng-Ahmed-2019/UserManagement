package com.ahmed.UserManagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDto {

    @Email(message = "Email is invalid")
    @NotBlank(message = "Email is required")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    // @Max(value = 100, message = "Email must be less than 100 characters")
    private String email;

    @NotBlank(message = "User Name is required")
    @Size(max = 50, message = "UserName must not exceed 50 characters")
    // @Max(value = 50, message = "UserName must be less than 50 characters")
    private String userName;

    @NotBlank(message = "Full Name is required")
    @Size(max = 30, message = "FullName must not exceed 30 characters")
    // @Max(value = 30, message = "FullName must be less than 30 characters")
    private String fullName;

    @NotBlank(message = "Password is required")
    @Size(max = 255, message = "Password must not exceed 255 characters")
    private String password;

    @NotEmpty(message = "At least one Role is required")
    private List<@NotNull @Positive Long> rolesIDs;
}