package shelfwise.io;

import shelfwise.engine.LibraryEngine;
import shelfwise.model.*;

import java.io.*;
import java.math.BigDecimal;
import java.util.*;

public class StatePersistenceManager {

    private static final String SEP = ";";

    public void save(String filePath, LibraryEngine engine, InventoryManager inventory) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // 1. Save BUDGET
            writer.write("BUDGET" + SEP + inventory.getBudget().toPlainString());
            writer.newLine();

            // 2. Save every BOOK with its copy count
            for (Map.Entry<Book, Integer> entry : inventory.getInventorySnapshot().entrySet()) {
                Book b = entry.getKey();
                int copies = entry.getValue();
                writer.write(String.join(SEP,
                        "BOOK",
                        b.isbn(),
                        b.title(),
                        b.author(),
                        b.genre().name(),
                        b.price().toPlainString(),
                        String.valueOf(copies)
                ));
                writer.newLine();
            }

            // 3. Save every REQUEST in exact FIFO order using Member 1's toSaveString()
            for (LibraryRequest req : engine.getPendingRequests()) {
                writer.write(req.toSaveString());
                writer.newLine();
            }
        }
    }

    public void load(String filePath, LibraryEngine engine, InventoryManager inventory)
            throws IOException, CorruptedSaveFileException {

        BigDecimal tempBudget = null;
        Map<Book, Integer> tempCatalog = new LinkedHashMap<>();
        Map<String, Book> booksByIsbn = new HashMap<>();
        Queue<LibraryRequest> tempQueue = new ArrayDeque<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNum = 0;

            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(SEP, -1);
                String type = parts[0].trim().toUpperCase();

                switch (type) {
                    case "BUDGET" -> {
                        if (parts.length != 2) {
                            throw new CorruptedSaveFileException("Line " + lineNum + ": Invalid BUDGET format.");
                        }
                        try {
                            tempBudget = new BigDecimal(parts[1].trim());
                            if (tempBudget.compareTo(BigDecimal.ZERO) < 0) {
                                throw new CorruptedSaveFileException("Line " + lineNum + ": Budget cannot be negative.");
                            }
                        } catch (NumberFormatException e) {
                            throw new CorruptedSaveFileException("Line " + lineNum + ": Invalid budget number.", e);
                        }
                    }

                    case "BOOK" -> {
                        // Format: BOOK;ISBN;TITLE;AUTHOR;GENRE;PRICE;COPIES
                        if (parts.length != 7) {
                            throw new CorruptedSaveFileException("Line " + lineNum + ": Expected 7 fields for BOOK.");
                        }
                        try {
                            String isbn = parts[1].trim();
                            String title = parts[2].trim();
                            String author = parts[3].trim();
                            Genre genre = Genre.valueOf(parts[4].trim().toUpperCase());
                            BigDecimal price = new BigDecimal(parts[5].trim());
                            int copies = Integer.parseInt(parts[6].trim());

                            if (copies < 0) {
                                throw new CorruptedSaveFileException("Line " + lineNum + ": Copy count cannot be negative.");
                            }

                            Book book = new Book(isbn, title, author, genre, price);
                            tempCatalog.put(book, copies);
                            booksByIsbn.put(isbn, book);
                        } catch (IllegalArgumentException e) {
                            throw new CorruptedSaveFileException("Line " + lineNum + ": Invalid BOOK field (" + e.getMessage() + ").", e);
                        }
                    }

                    case "REQUEST" -> tempQueue.add(parseRequest(parts, booksByIsbn, lineNum));

                    default -> throw new CorruptedSaveFileException(
                            "Line " + lineNum + ": Unknown record type '" + type + "'."
                    );
                }
            }
        }

        if (tempBudget == null) {
            throw new CorruptedSaveFileException("Missing BUDGET record in save file.");
        }

        // Transactional commit: only replace live state once the entire file parses cleanly
        inventory.restoreState(tempCatalog, tempBudget);
        engine.restoreQueue(tempQueue);
    }

    private LibraryRequest parseRequest(String[] parts, Map<String, Book> booksByIsbn, int lineNum)
            throws CorruptedSaveFileException {
        if (parts.length < 5) {
            throw new CorruptedSaveFileException("Line " + lineNum + ": Incomplete REQUEST line.");
        }

        String subType = parts[1].trim().toUpperCase();
        String reqId = parts[2].trim();
        String memberName = parts[3].trim();

        try {
            return switch (subType) {
                case "BORROW" -> {
                    if (parts.length != 5) {
                        throw new CorruptedSaveFileException("Line " + lineNum + ": Invalid BORROW format.");
                    }
                    Book book = findBook(parts[4].trim(), booksByIsbn, lineNum);
                    yield new BorrowRequest(reqId, memberName, book);
                }
                case "RESERVATION" -> {
                    if (parts.length != 5) {
                        throw new CorruptedSaveFileException("Line " + lineNum + ": Invalid RESERVATION format.");
                    }
                    Book book = findBook(parts[4].trim(), booksByIsbn, lineNum);
                    yield new ReservationRequest(reqId, memberName, book);
                }
                case "RETURN" -> {
                    if (parts.length != 6) {
                        throw new CorruptedSaveFileException("Line " + lineNum + ": RETURN must include late days.");
                    }
                    Book book = findBook(parts[4].trim(), booksByIsbn, lineNum);
                    int lateDays = Integer.parseInt(parts[5].trim());
                    yield new ReturnRequest(reqId, memberName, book, lateDays);
                }
                case "READING_PACK" -> {
                    if (parts.length != 5) {
                        throw new CorruptedSaveFileException("Line " + lineNum + ": Invalid READING_PACK format.");
                    }
                    String[] isbns = parts[4].split(",");
                    List<Book> packBooks = new ArrayList<>();
                    for (String rawIsbn : isbns) {
                        packBooks.add(findBook(rawIsbn.trim(), booksByIsbn, lineNum));
                    }
                    yield new CourseReadingPackRequest(reqId, memberName, packBooks);
                }
                default -> throw new CorruptedSaveFileException(
                        "Line " + lineNum + ": Unknown request type '" + subType + "'."
                );
            };
        } catch (IllegalArgumentException e) {
            throw new CorruptedSaveFileException("Line " + lineNum + ": Invalid request data (" + e.getMessage() + ").", e);
        }
    }

    private Book findBook(String isbn, Map<String, Book> booksByIsbn, int lineNum)
            throws CorruptedSaveFileException {
        Book book = booksByIsbn.get(isbn);
        if (book == null) {
            throw new CorruptedSaveFileException("Line " + lineNum + ": Unknown ISBN '" + isbn + "'.");
        }
        return book;
    }
}
