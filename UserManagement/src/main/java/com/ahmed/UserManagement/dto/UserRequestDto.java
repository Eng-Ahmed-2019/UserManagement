package com.ahmed.UserManagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;
import java.math.BigDecimal;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMin;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDto {

    @Email(message = "Email is invalid")
    @NotBlank(message = "Email is required")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "User Name is required")
    @Size(max = 50, message = "UserName must not exceed 50 characters")
    private String userName;

    @NotBlank(message = "Full Name is required")
    @Size(max = 30, message = "FullName must not exceed 30 characters")
    private String fullName;

    @NotBlank(message = "Password is required")
    @Size(max = 255, message = "Password must not exceed 255 characters")
    private String password;

    private List<@NotNull @Positive Long> rolesIDs;

    // @NotBlank(message = "Currency is required") // Stop it for update
    @Pattern(regexp = "^[A-Za-z]{3}$", message = "Currency must be a valid 3-letter format")
    private String currency;

    // @NotNull(message = "Balance is required")
    // @NotBlank(message = "Balance is required") // Stop it for update...
    @DecimalMin(value = "0.0", inclusive = true, message = "Balance must be zero or greater")
    @Digits(integer = 12, fraction = 2, message = "Invalid balance format")
    // @Positive // accept integer numbers only and refuse zero or negative
    // number...
    // @PositiveOrZero
    private BigDecimal balance;
}