package com.learnjava.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for successful library event publication.
 * Wraps the library event with a success message.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LibraryEventResponse {

    private LibraryEvent event;
    private String message;
    private Integer statusCode;
}
