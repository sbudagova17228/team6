package shelfwise.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public record LogEntry(LocalDateTime timestamp, LogLevel level, String message) implements Loggable {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public LogEntry {
        Objects.requireNonNull(timestamp, "Timestamp cannot be null");
        Objects.requireNonNull(level, "Log level cannot be null");
        Objects.requireNonNull(message, "Message cannot be null");
    }

    public static LogEntry of(LogLevel level, String message) {
        return new LogEntry(LocalDateTime.now(), level, message);
    }

    @Override
    public String toLogLine() {
        return "[" + timestamp.format(FORMAT) + "] [" + level + "] " + message;
    }

    @Override
    public String toString() {
        return toLogLine();
    }
}
