package shelfwise.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;

public class StatisticsService {

    public static final int LOW_STOCK_THRESHOLD = 2;

    private final List<LibraryRequest> processed = new ArrayList<>();
    private final List<LibraryRequest> failed = new ArrayList<>();

    public synchronized void recordSuccess(LibraryRequest request) {
        Objects.requireNonNull(request, "Request cannot be null");
        processed.add(request);
    }

    public synchronized void recordFailure(LibraryRequest request) {
        Objects.requireNonNull(request, "Request cannot be null");
        failed.add(request);
    }

    public synchronized int getProcessedCount() {
        return processed.size();
    }

    public synchronized int getFailedCount() {
        return failed.size();
    }

    public synchronized BigDecimal getTotalRevenue() {
        return processed.stream()
                .map(LibraryRequest::getFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public synchronized Map<String, Long> getProcessedByType() {
        return processed.stream()
                .collect(Collectors.groupingBy(LibraryRequest::getRequestType, TreeMap::new, Collectors.counting()));
    }

    public synchronized Map<String, Long> getFailedByType() {
        return failed.stream()
                .collect(Collectors.groupingBy(LibraryRequest::getRequestType, TreeMap::new, Collectors.counting()));
    }

    public synchronized Map<String, BigDecimal> getRevenueByType() {
        return processed.stream()
                .collect(Collectors.groupingBy(
                        LibraryRequest::getRequestType,
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, LibraryRequest::getFee, BigDecimal::add)));
    }

    public synchronized Optional<BookDemand> getMostRequestedBook() {
        return Stream.concat(processed.stream(), failed.stream())
                .flatMap(request -> request.getRequiredCopies().keySet().stream())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet()
                .stream()
                .map(entry -> new BookDemand(entry.getKey(), entry.getValue()))
                .max(Comparator.comparingLong(BookDemand::timesRequested)
                        .thenComparing(demand -> demand.book().title(), Comparator.reverseOrder()));
    }

    public List<Map.Entry<Book, Integer>> getLowStockBooks(Map<Book, Integer> inventorySnapshot) {
        Objects.requireNonNull(inventorySnapshot, "Inventory snapshot cannot be null");
        return inventorySnapshot.entrySet()
                .stream()
                .filter(entry -> entry.getValue() < LOW_STOCK_THRESHOLD)
                .sorted(Comparator.comparing((Map.Entry<Book, Integer> entry) -> entry.getKey().title()))
                .collect(Collectors.toList());
    }

    public synchronized String buildReport(Map<Book, Integer> inventorySnapshot) {
        StringBuilder report = new StringBuilder();
        report.append("============ LIBRARY STATISTICS ============\n");
        report.append(" Processed requests : ").append(getProcessedCount()).append('\n');
        report.append(" Failed requests    : ").append(getFailedCount()).append('\n');
        report.append(" Total income       : $").append(getTotalRevenue().toPlainString()).append('\n');

        report.append("\n Processed by type:\n");
        Map<String, Long> byType = getProcessedByType();
        Map<String, BigDecimal> revenueByType = getRevenueByType();
        if (byType.isEmpty()) {
            report.append("   (nothing processed yet)\n");
        } else {
            byType.forEach((type, count) -> report
                    .append("   ").append(String.format("%-13s", type))
                    .append(": ").append(count)
                    .append("  (income $").append(revenueByType.get(type).toPlainString()).append(")\n"));
        }

        Map<String, Long> failedByType = getFailedByType();
        if (!failedByType.isEmpty()) {
            report.append("\n Failed by type:\n");
            failedByType.forEach((type, count) -> report
                    .append("   ").append(String.format("%-13s", type))
                    .append(": ").append(count).append('\n'));
        }

        report.append("\n Most requested book: ");
        report.append(getMostRequestedBook()
                .map(demand -> "'" + demand.book().title() + "' (" + demand.timesRequested() + " requests)")
                .orElse("none yet"));
        report.append('\n');

        report.append("\n Books with fewer than ").append(LOW_STOCK_THRESHOLD).append(" copies:\n");
        List<Map.Entry<Book, Integer>> lowStock = getLowStockBooks(inventorySnapshot);
        if (lowStock.isEmpty()) {
            report.append("   (none)\n");
        } else {
            lowStock.forEach(entry -> report
                    .append("   ").append(entry.getKey().title())
                    .append(": ").append(entry.getValue()).append('\n'));
        }
        report.append("============================================");
        return report.toString();
    }
}
