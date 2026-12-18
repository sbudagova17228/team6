package shelfwise.ui;

import shelfwise.io.CorruptedSaveFileException;
import shelfwise.io.StatePersistenceManager;
import shelfwise.model.*;
import shelfwise.service.LibraryEngine;
import shelfwise.service.LogEntry;
import shelfwise.service.NoDeskAvailableException;
import shelfwise.service.ProcessResult;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleMenu {

    private static final String DEFAULT_FILE = "library_save.txt";

    private final LibraryEngine engine;
    private final StatePersistenceManager persistence;
    private final Scanner scanner;

    public ConsoleMenu(LibraryEngine engine, StatePersistenceManager persistence) {
        this.engine = engine;
        this.persistence = persistence;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean active = true;

        while (active) {
            printHeader();
            printMenu();

            String input = readLine("Enter choice: ");

            active = switch (input) {
                case "1" -> {
                    processNext();
                    yield true;
                }
                case "2" -> {
                    viewPendingRequests();
                    yield true;
                }
                case "3" -> {
                    viewCatalog();
                    yield true;
                }
                case "4" -> {
                    restockBook();
                    yield true;
                }
                case "5" -> {
                    viewActivityLog();
                    yield true;
                }
                case "6" -> {
                    viewStatistics();
                    yield true;
                }
                case "7" -> {
                    saveToFile();
                    yield true;
                }
                case "8" -> {
                    loadFromFile();
                    yield true;
                }
                case "0" -> {
                    System.out.println("Closing ShelfWise...");
                    yield false;
                }
                default -> {
                    System.out.println("Invalid option. Please enter 0-8.");
                    yield true;
                }
            };
        }
    }

    private void printHeader() {
        System.out.println("\n--------------------------------------------------------------------");
        System.out.println(engine.getStatusLine());
        System.out.println("--------------------------------------------------------------------");
    }

    private void printMenu() {
        System.out.println("1. Process Next Request");
        System.out.println("2. View Pending Requests");
        System.out.println("3. View Inventory & Budget");
        System.out.println("4. Restock Book");
        System.out.println("5. View Activity Log");
        System.out.println("6. View Library Statistics");
        System.out.println("7. Save Library State");
        System.out.println("8. Load Library State");
        System.out.println("0. Exit");
    }

    private void processNext() {
        try {
            Optional<ProcessResult> result = engine.processNextRequest();
            if (result.isPresent()) {
                System.out.println(result.get().toDisplayString());
            } else {
                System.out.println("No pending requests in queue.");
            }
        } catch (InsufficientCopiesException | NoDeskAvailableException e) {
            System.out.println("Request failed: " + e.getMessage());
        }
    }

    private void viewPendingRequests() {
        List<LibraryRequest> pending = engine.getPendingSnapshot();
        System.out.println("\n--- Pending Requests (" + pending.size() + ") ---");
        if (pending.isEmpty()) {
            System.out.println("(queue is empty)");
            return;
        }
        for (int i = 0; i < pending.size(); i++) {
            LibraryRequest r = pending.get(i);
            System.out.printf("%d. [#%s] %s | %s | %s%n",
                    i + 1, r.get_requestId(), r.getRequestType(), r.get_memberName(), r.getSummary());
        }
    }

    private void viewCatalog() {
        System.out.println("\n--- Current Inventory (Budget: " + LibraryEngine.formatMoney(engine.getBudget()) + ") ---");
        for (Book book : engine.getCatalog()) {
            int copies = engine.getAvailableCopies(book);
            System.out.printf("%-15s | Copies: %-3d | %-7s | %s (%s)%n",
                    book.isbn(), copies, LibraryEngine.formatMoney(book.price()), book.title(), book.author());
        }
    }

    private void restockBook() {
        String isbn = readLine("Enter ISBN to restock: ");
        Optional<Book> target = engine.findBookByIsbn(isbn);
        if (target.isEmpty()) {
            System.out.println("No book found with ISBN: " + isbn);
            return;
        }

        int quantity = readNonNegativeInt("Enter quantity to order (0 to cancel): ");
        if (quantity == 0) {
            System.out.println("Restock cancelled.");
            return;
        }

        try {
            engine.orderCopies(target.get(), quantity);
            System.out.println("Ordered " + quantity + " copies of '" + target.get().title() + "'.");
        } catch (InsufficientBudgetException e) {
            System.out.println("Cannot restock: " + e.getMessage());
        }
    }

    private void viewActivityLog() {
        List<LogEntry> entries = engine.getRecentLog(15);
        System.out.println("\n--- Recent Activity Log ---");
        if (entries.isEmpty()) {
            System.out.println("(no log entries yet)");
            return;
        }
        for (LogEntry entry : entries) {
            System.out.println(entry.toLogLine());
        }
    }

    private void viewStatistics() {
        System.out.println("\n" + engine.getStatisticsReport());
    }

    private void saveToFile() {
        String path = readLineWithDefault("File path to save", DEFAULT_FILE);
        try {
            persistence.save(path, engine);
            System.out.println("Saved state to " + path);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        String path = readLineWithDefault("File path to load", DEFAULT_FILE);
        try {
            persistence.load(path, engine);
            System.out.println("Loaded state from " + path);
        } catch (CorruptedSaveFileException e) {
            System.out.println("Corrupted save file (current state kept): " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error reading file (current state kept): " + e.getMessage());
        }
    }

    // --- Safe Console Input Methods ---

    private String readLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    private String readLineWithDefault(String prompt, String defaultValue) {
        System.out.print(prompt + " [Enter for " + defaultValue + "]: ");
        String text = scanner.nextLine().trim();
        return text.isEmpty() ? defaultValue : text;
    }

    private int readNonNegativeInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                int num = Integer.parseInt(raw);
                if (num >= 0) {
                    return num;
                }
                System.out.println("Please enter 0 or a positive number.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }
}
