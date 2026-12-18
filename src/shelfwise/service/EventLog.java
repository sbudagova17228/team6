package shelfwise.service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class EventLog<T extends Loggable> {

    private static final int MAX_ENTRIES_IN_MEMORY = 1000;

    private final List<T> entries = new ArrayList<>();
    private final String logFileName;
    private boolean fileErrorReported = false;

    public EventLog(String logFileName) {
        Objects.requireNonNull(logFileName, "Log file name cannot be null");
        if (logFileName.isBlank()) {
            throw new IllegalArgumentException("Log file name cannot be blank");
        }
        this.logFileName = logFileName;
    }

    public synchronized void add(T item) {
        Objects.requireNonNull(item, "Log item cannot be null");
        entries.add(item);
        if (entries.size() > MAX_ENTRIES_IN_MEMORY) {
            entries.remove(0);
        }
        appendToFile(item);
    }

    public synchronized List<T> last(int n) {
        if (n <= 0) {
            return List.of();
        }
        int from = Math.max(0, entries.size() - n);
        return new ArrayList<>(entries.subList(from, entries.size()));
    }

    public synchronized List<T> getAll() {
        return new ArrayList<>(entries);
    }

    public synchronized List<T> find(Predicate<? super T> condition) {
        Objects.requireNonNull(condition, "Condition cannot be null");
        return entries.stream()
                .filter(condition)
                .collect(Collectors.toList());
    }

    public synchronized int size() {
        return entries.size();
    }

    public String getLogFileName() {
        return logFileName;
    }

    private void appendToFile(T item) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFileName, true))) {
            writer.write(item.toLogLine());
            writer.newLine();
        } catch (IOException e) {
            if (!fileErrorReported) {
                fileErrorReported = true;
                System.err.println("Warning: cannot write to " + logFileName + " (" + e.getMessage() + ")");
            }
        }
    }
}
