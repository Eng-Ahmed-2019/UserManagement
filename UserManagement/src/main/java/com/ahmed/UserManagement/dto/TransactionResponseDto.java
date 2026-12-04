package com.ahmed.UserManagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.math.BigDecimal;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponseDto {

    @JsonProperty
    private Long id;

    @JsonProperty
    private BigDecimal amount;

    @JsonProperty
    private Long sourceAccountId;

    @JsonProperty
    private Long destAccountId;

    @JsonProperty
    private String status;

    @JsonProperty
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-DD HH:mm:ss", timezone = "Africa/Cairo")
    private Instant createdAt;
}