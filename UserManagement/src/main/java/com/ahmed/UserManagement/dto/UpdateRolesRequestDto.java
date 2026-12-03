package com.ahmed.UserManagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRolesRequestDto {

    @NotEmpty(message = "At least one Role is required")
    private List<@NotNull @Positive Long> rolesIDs;
}