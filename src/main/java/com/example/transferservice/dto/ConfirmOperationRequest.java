package com.example.transferservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ConfirmOperationRequest {

    @NotBlank(message = "Operation ID is required")
    @JsonProperty("operationId")
    private String operationId;

    @NotBlank(message = "Verification code is required")
    @Size(min = 4, max = 4, message = "Code must be 4 digits")
    @Pattern(regexp = "\\d{4}", message = "Code must contain only digits")
    @JsonProperty("code")
    private String code;
}
