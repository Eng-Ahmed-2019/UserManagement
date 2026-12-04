package com.ahmed.UserManagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;
import java.time.Instant;
import java.util.ArrayList;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {

    @JsonProperty
    private Long id;

    @JsonProperty
    private String email;

    @JsonProperty
    private String username;

    @JsonProperty
    private String fullname;

    @JsonProperty
    private boolean enabled;

    @JsonProperty
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-DD HH:mm:ss", timezone = "Africa/Cairo")
    private Instant createdAt;

    @JsonProperty
    private List<String> roles = new ArrayList<>();
}