package com.ahmed.UserManagement.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDTO {

    @NotBlank(message = "UserName is Required")
    // @JsonProperty("user_name")
    @Size(min = 3, max = 50, message = "UserName must be (from 3 to 50) characters")
    private String username;

    @NotBlank(message = "Password is Required")
    // @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(min = 8, max = 20, message = "Password must be (from 8 to 20) characters")
    private String password;

    @NotBlank(message = "Email is Required")
    @Email(message = "invalid Email")
    @Size(max = 100, message = "email must be less than 100 characters")
    private String email;

    @NotBlank(message = "FullName is Required")
    @Size(max = 50, message = "FullName must be less than 50 characters")
    private String fullname;
}