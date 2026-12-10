package com.ahmed.UserManagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.validation.constraints.Positive;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRolesRequestDto {

    private List<@Positive Long> rolesIDs;
}