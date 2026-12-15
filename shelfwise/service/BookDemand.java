package shelfwise.service;

import java.util.Objects;
import shelfwise.model.Book;

public record BookDemand(Book book, long timesRequested) {

    public BookDemand {
        Objects.requireNonNull(book, "Book cannot be null");
        if (timesRequested < 0) {
            throw new IllegalArgumentException("Count cannot be negative");
        }
    }
}
