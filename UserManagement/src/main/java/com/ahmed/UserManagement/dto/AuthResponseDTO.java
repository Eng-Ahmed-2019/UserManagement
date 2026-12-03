package com.ahmed.UserManagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;
import java.util.ArrayList;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {

    @JsonProperty
    private String username;

    @JsonProperty
    private String accessToken;

    @JsonProperty
    public String refreshToken;

    @JsonProperty
    private List<String> roles = new ArrayList<>();
}