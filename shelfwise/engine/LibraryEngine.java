package shelfwise.engine;

import shelfwise.model.*;

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

public class LibraryEngine {

    private final InventoryManager inventory;
    private final Queue<LibraryRequest> pendingQueue = new ArrayDeque<>();
    private int processedCount = 0;
    private int failedCount = 0;

    public LibraryEngine(InventoryManager inventory) {
        this.inventory = inventory;
    }

    public InventoryManager getInventory() {
        return inventory;
    }

    public BigDecimal getBudget() {
        return inventory.getBudget();
    }

    public int getPendingCount() {
        return pendingQueue.size();
    }

    public int getProcessedCount() {
        return processedCount;
    }

    public int getFailedCount() {
        return failedCount;
    }

    public List<LibraryRequest> getPendingRequests() {
        return List.copyOf(pendingQueue);
    }

    public void enqueueRequest(LibraryRequest request) {
        if (request != null) {
            pendingQueue.add(request);
        }
    }

    public String processNextRequest() throws InsufficientCopiesException {
        LibraryRequest next = pendingQueue.poll();
        if (next == null) {
            return "No pending requests in queue.";
        }
        try {
            next.applyInventoryChange(inventory);
            inventory.addIncome(next.getFee());
            processedCount++;
            return "Processed [" + next.get_requestId() + "] " + next.getSummary();
        } catch (InsufficientCopiesException e) {
            failedCount++;
            throw e;
        }
    }

    public void restockBook(Book book, int quantity) throws InsufficientBudgetException {
        inventory.orderCopies(book, quantity);
    }

    public void restoreQueue(Queue<LibraryRequest> newQueue) {
        pendingQueue.clear();
        pendingQueue.addAll(newQueue);
        processedCount = 0;
        failedCount = 0;
    }

    public void loadDefaultRequests() {
        pendingQueue.clear();
        for (Book b : inventory.getInventorySnapshot().keySet()) {
            pendingQueue.add(new BorrowRequest("R-0001", "Leyla H.", b));
            break;
        }
    }
}
