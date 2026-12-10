package com.ahmed.UserManagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMin;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDTO {

    @NotBlank(message = "UserName is Required")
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

    @NotBlank(message = "Currency is required")
    @Pattern(regexp = "^[A-Za-z]{3}$", message = "Currency must be a valid 3-letter format")
    private String currency;

    @NotNull(message = "Balance is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Balance must be zero or greater")
    @Digits(integer = 12, fraction = 2, message = "Invalid balance format")
    // @Positive // accept integer numbers only and refuse zero or negative
    // number...
    // @PositiveOrZero
    private BigDecimal balance;
}