package shelfwise.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.stream.Collectors;
import shelfwise.desk.AcademicServicesDesk;
import shelfwise.desk.CirculationDesk;
import shelfwise.desk.IDesk;
import shelfwise.desk.ReservationDesk;
import shelfwise.model.Book;
import shelfwise.model.InsufficientBudgetException;
import shelfwise.model.InsufficientCopiesException;
import shelfwise.model.InventoryManager;
import shelfwise.model.LibraryRequest;

public final class LibraryEngine {

    public static final int MAX_PENDING_REQUESTS = 30;
    public static final String DEFAULT_LOG_FILE = "activity.log";

    private final Queue<LibraryRequest> queue = new LinkedList<>();
    private final List<IDesk> desks;
    private final InventoryManager inventory;
    private final EventLog<LogEntry> eventLog;
    private final StatisticsService statistics;
    private final RequestGenerator generator;
    private int requestCounter = 0;

    public LibraryEngine(InventoryManager inventory) {
        this(inventory,
                List.of(new CirculationDesk(), new ReservationDesk(), new AcademicServicesDesk()),
                new EventLog<>(DEFAULT_LOG_FILE));
    }

    public LibraryEngine(InventoryManager inventory, List<IDesk> desks, EventLog<LogEntry> eventLog) {
        this.inventory = Objects.requireNonNull(inventory, "Inventory cannot be null");
        Objects.requireNonNull(desks, "Desks cannot be null");
        this.desks = List.copyOf(desks);
        this.eventLog = Objects.requireNonNull(eventLog, "Event log cannot be null");
        this.statistics = new StatisticsService();
        this.generator = new RequestGenerator(this);
    }

    public void start() {
        log(LogLevel.INFO, "Library opened. Request generator started.");
        generator.start();
    }

    public void shutdown() {
        generator.stop();
        log(LogLevel.INFO, "Library closed. Request generator stopped.");
    }

    public synchronized boolean enqueueRequest(LibraryRequest request) {
        Objects.requireNonNull(request, "Request cannot be null");
        if (queue.size() >= MAX_PENDING_REQUESTS) {
            log(LogLevel.WARNING, "Queue is full (" + MAX_PENDING_REQUESTS + "). Request #"
                    + request.get_requestId() + " from " + request.get_memberName() + " was turned away.");
            return false;
        }
        queue.offer(request);
        log(LogLevel.INFO, "New Request: " + request.getSummary() + " (" + request.get_memberName() + ")");
        return true;
    }

    public synchronized LibraryRequest pollNextRequest() {
        return queue.poll();
    }

    public synchronized List<LibraryRequest> getPendingSnapshot() {
        return new ArrayList<>(queue);
    }

    public synchronized int getPendingCount() {
        return queue.size();
    }

    public synchronized String nextRequestId() {
        requestCounter++;
        return String.format("R-%04d", requestCounter);
    }

    public synchronized Optional<ProcessResult> processNextRequest()
            throws InsufficientCopiesException, NoDeskAvailableException {
        LibraryRequest request = pollNextRequest();
        if (request == null) {
            log(LogLevel.WARNING, "Process requested, but the queue is empty.");
            return Optional.empty();
        }

        Optional<IDesk> desk = findDeskFor(request);
        if (desk.isEmpty()) {
            statistics.recordFailure(request);
            String message = "Cannot process #" + request.get_requestId() + " - no desk can handle "
                    + request.getRequestType() + " requests!";
            log(LogLevel.ERROR, message);
            throw new NoDeskAvailableException(message);
        }

        String deskName = readableName(desk.get());
        try {
            desk.get().handle(request, inventory);
        } catch (InsufficientCopiesException e) {
            statistics.recordFailure(request);
            String message = "Cannot process #" + request.get_requestId() + " - no copies of "
                    + describeMissingBooks(request) + " left!";
            log(LogLevel.ERROR, message);
            throw new InsufficientCopiesException(message);
        }

        statistics.recordSuccess(request);
        BigDecimal fee = request.getFee();
        log(LogLevel.INFO, "Processed #" + request.get_requestId() + " " + request.getRequestType()
                + " (" + request.get_memberName() + ") at " + deskName + ": " + request.getSummary()
                + ". Budget +" + formatMoney(fee));
        return Optional.of(new ProcessResult(request, deskName, fee, inventory.getBudget()));
    }

    private Optional<IDesk> findDeskFor(LibraryRequest request) {
        return desks.stream()
                .filter(desk -> desk.canHandle(request))
                .findFirst();
    }

    private String describeMissingBooks(LibraryRequest request) {
        String missing = request.getRequiredCopies().entrySet()
                .stream()
                .filter(entry -> inventory.getAvailableCopies(entry.getKey()) < entry.getValue())
                .map(entry -> "'" + entry.getKey().title() + "'")
                .collect(Collectors.joining(", "));
        return missing.isEmpty() ? "the requested books" : missing;
    }

    private static String readableName(IDesk desk) {
        return desk.getClass().getSimpleName().replaceAll("([a-z])([A-Z])", "$1 $2");
    }

    public synchronized void orderCopies(Book book, int quantity) throws InsufficientBudgetException {
        Objects.requireNonNull(book, "Book cannot be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        try {
            inventory.orderCopies(book, quantity);
        } catch (InsufficientBudgetException e) {
            BigDecimal cost = book.price().multiply(BigDecimal.valueOf(quantity));
            String message = "Cannot order " + quantity + " copies of '" + book.title() + "' - cost "
                    + formatMoney(cost) + ", budget only " + formatMoney(inventory.getBudget());
            log(LogLevel.ERROR, message);
            throw new InsufficientBudgetException(message);
        }
        log(LogLevel.INFO, "Ordered " + quantity + " copies of '" + book.title() + "'. Budget now "
                + formatMoney(inventory.getBudget()));
    }

    public synchronized List<Book> getCatalog() {
        return inventory.getInventorySnapshot().keySet()
                .stream()
                .sorted(Comparator.comparing(Book::title))
                .collect(Collectors.toList());
    }

    public synchronized Optional<Book> findBookByIsbn(String isbn) {
        if (isbn == null) {
            return Optional.empty();
        }
        String wanted = isbn.trim();
        return inventory.getInventorySnapshot().keySet()
                .stream()
                .filter(book -> book.isbn().equals(wanted))
                .findFirst();
    }

    public synchronized Map<Book, Integer> getInventorySnapshot() {
        return inventory.getInventorySnapshot();
    }

    public synchronized int getAvailableCopies(Book book) {
        return inventory.getAvailableCopies(book);
    }

    public synchronized BigDecimal getBudget() {
        return inventory.getBudget();
    }

    public synchronized void restoreState(Map<Book, Integer> newInventory, BigDecimal newBudget,
                                          List<LibraryRequest> newQueue) {
        Objects.requireNonNull(newQueue, "Queue cannot be null");
        for (LibraryRequest request : newQueue) {
            Objects.requireNonNull(request, "Request in queue cannot be null");
        }
        inventory.restoreState(newInventory, newBudget);
        queue.clear();
        queue.addAll(newQueue);
        int highestLoadedId = newQueue.stream()
                .map(LibraryRequest::get_requestId)
                .filter(id -> id.matches("R-\\d+"))
                .mapToInt(id -> Integer.parseInt(id.substring(2)))
                .max()
                .orElse(0);
        requestCounter = Math.max(requestCounter, highestLoadedId);
        log(LogLevel.INFO, "State restored: " + newInventory.size() + " books, " + newQueue.size()
                + " pending requests, budget " + formatMoney(inventory.getBudget()));
    }

    public void log(LogLevel level, String message) {
        eventLog.add(LogEntry.of(level, message));
    }

    public List<LogEntry> getRecentLog(int n) {
        return eventLog.last(n);
    }

    public List<LogEntry> getLogByLevel(LogLevel level) {
        return eventLog.find(entry -> entry.level() == level);
    }

    public int getProcessedCount() {
        return statistics.getProcessedCount();
    }

    public int getFailedCount() {
        return statistics.getFailedCount();
    }

    public StatisticsService getStatistics() {
        return statistics;
    }

    public synchronized String getStatisticsReport() {
        return statistics.buildReport(inventory.getInventorySnapshot());
    }

    public synchronized String getStatusLine() {
        return "Pending: " + queue.size()
                + " | Budget: " + formatMoney(inventory.getBudget())
                + " | Processed: " + statistics.getProcessedCount()
                + " | Failed: " + statistics.getFailedCount();
    }

    public boolean isGeneratorRunning() {
        return generator.isRunning();
    }

    public static String formatMoney(BigDecimal amount) {
        return "$" + amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
