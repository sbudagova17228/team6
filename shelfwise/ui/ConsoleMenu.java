package shelfwise.ui;

import shelfwise.engine.LibraryEngine;
import shelfwise.io.CorruptedSaveFileException;
import shelfwise.io.StatePersistenceManager;
import shelfwise.model.*;

import java.io.IOException;
import java.util.Scanner;

public class ConsoleMenu {

    private static final String DEFAULT_FILE = "library_save.txt";

    private final LibraryEngine engine;
    private final InventoryManager inventory;
    private final StatePersistenceManager persistence;
    private final Scanner scanner;

    public ConsoleMenu(LibraryEngine engine, InventoryManager inventory, StatePersistenceManager persistence) {
        this.engine = engine;
        this.inventory = inventory;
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
                    restockBook();
                    yield true;
                }
                case "3" -> {
                    viewCatalog();
                    yield true;
                }
                case "4" -> {
                    saveToFile();
                    yield true;
                }
                case "5" -> {
                    loadFromFile();
                    yield true;
                }
                case "0" -> {
                    System.out.println("Goodbye!");
                    yield false;
                }
                default -> {
                    System.out.println("Invalid option. Please enter 0-5.");
                    yield true;
                }
            };
        }
    }

    private void printHeader() {
        System.out.println("\n--------------------------------------------------------------------");
        System.out.printf("Pending: %d | Budget: $%.2f | Processed: %d | Failed: %d%n",
                engine.getPendingCount(),
                engine.getBudget(),
                engine.getProcessedCount(),
                engine.getFailedCount());
        System.out.println("--------------------------------------------------------------------");
    }

    private void printMenu() {
        System.out.println("1. Process Next Request");
        System.out.println("2. Restock Book");
        System.out.println("3. View Inventory");
        System.out.println("4. Save Library State");
        System.out.println("5. Load Library State");
        System.out.println("0. Exit");
    }

    private void processNext() {
        try {
            String message = engine.processNextRequest();
            System.out.println(message);
        } catch (InsufficientCopiesException e) {
            System.out.println("Request failed: " + e.getMessage());
        }
    }

    private void restockBook() {
        String isbn = readLine("Enter ISBN to restock: ");
        Book target = findBookByIsbn(isbn);
        if (target == null) {
            System.out.println("No book found with ISBN: " + isbn);
            return;
        }

        int quantity = readNonNegativeInt("Enter quantity to order (0 to cancel): ");
        if (quantity == 0) {
            System.out.println("Restock cancelled.");
            return;
        }

        try {
            engine.restockBook(target, quantity);
            System.out.println("Ordered " + quantity + " copies of '" + target.title() + "'.");
        } catch (InsufficientBudgetException e) {
            System.out.println("Cannot restock: " + e.getMessage());
        }
    }

    private Book findBookByIsbn(String isbn) {
        for (Book book : inventory.getInventorySnapshot().keySet()) {
            if (book.isbn().equals(isbn)) {
                return book;
            }
        }
        return null;
    }

    private void viewCatalog() {
        System.out.println("\n--- Current Inventory ---");
        inventory.getInventorySnapshot().forEach((book, copies) ->
                System.out.printf("%-15s | Copies: %-3d | $%-6.2f | %s (%s)%n",
                        book.isbn(), copies, book.price(), book.title(), book.author())
        );
    }

    private void saveToFile() {
        String path = readLineWithDefault("File path to save", DEFAULT_FILE);
        try {
            persistence.save(path, engine, inventory);
            System.out.println("Saved state to " + path);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        String path = readLineWithDefault("File path to load", DEFAULT_FILE);
        try {
            persistence.load(path, engine, inventory);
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
