package com.ahmed.UserManagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponseDTO {

    @JsonProperty
    private Long id;

    @JsonProperty
    private String currency;

    @JsonProperty
    private BigDecimal balance;

    @JsonProperty
    private String accountNumber;
}