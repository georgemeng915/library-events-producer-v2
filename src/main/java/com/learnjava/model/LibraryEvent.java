package com.learnjava.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a library event containing event type and book details.
 * libraryEventId is required for UPDATE events and should be null for ADD events.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LibraryEvent {

    private Long libraryEventId;

    @NotNull(message = "Event type cannot be null")
    private EventType eventType;

    @NotNull(message = "Book cannot be null")
    @Valid
    private Book book;
}
