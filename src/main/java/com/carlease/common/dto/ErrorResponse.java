package com.carlease.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Standard error response for all microservices")
public class ErrorResponse {

    @Schema(description = "HTTP status code", example = "400")
    private String code;

    @Schema(description = "Error message", example = "Invalid request")
    private String message;

    @Schema(description = "Timestamp when the error occurred", example = "2025-08-13T10:15:30Z")
    private String timestamp;

    @Schema(description = "Request path that caused the error", example = "/api/cars")
    private String path;
}
