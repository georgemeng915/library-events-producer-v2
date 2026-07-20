package com.learnjava.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for error scenarios.
 * Contains error details with status, status code, message, and list of error details.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    private String status;
    private Integer statusCode;
    private String message;
    private List<String> errors;
}
