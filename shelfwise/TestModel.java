package shelfwise;

import java.math.BigDecimal;
import java.util.List;
import shelfwise.desk.*;
import shelfwise.model.*;

public class TestModel {
    public static void main(String[] args) throws Exception {
        InventoryManager inv = InventoryManager.createDefault();

        List<Book> stockedBooks = inv.getInventorySnapshot().keySet().stream()
                .filter(b -> inv.getAvailableCopies(b) >= 2)
                .toList();
        Book bookA = stockedBooks.get(0);
        Book bookB = stockedBooks.get(1);
        Book bookC = stockedBooks.get(2);

        List<IDesk> desks = List.of(
            new CirculationDesk(),
            new ReservationDesk(),
            new AcademicServicesDesk()
        );

        List<LibraryRequest> requests = List.of(
            new BorrowRequest("R-01", "Aylin", bookA),
            new ReturnRequest("R-02", "Murad", bookA, 2),
            new ReservationRequest("R-03", "Nigar", bookB),
            new CourseReadingPackRequest("R-04", "Kamran", List.of(bookB, bookC))
        );

        for (LibraryRequest req : requests) {
            for (IDesk desk : desks) {
                if (desk.canHandle(req)) {
                    desk.handle(req, inv);
                    System.out.println("Handled: " + req.getSummary() + " | Budget: " + inv.getBudget());
                    break;
                }
            }
        }

        Book outOfStock = new Book("978-0000000000", "Empty Book", "Author", Genre.FICTION, new BigDecimal("10.00"));

        int copiesBefore = inv.getAvailableCopies(bookC);
        BigDecimal budgetBefore = inv.getBudget();
        LibraryRequest failingPack = new CourseReadingPackRequest("R-05", "Leyla", List.of(bookC, outOfStock));

        try {
            new AcademicServicesDesk().handle(failingPack, inv);
            System.out.println("FAIL: Expected InsufficientCopiesException");
        } catch (InsufficientCopiesException e) {
            boolean unchanged = (inv.getAvailableCopies(bookC) == copiesBefore)
                    && inv.getBudget().equals(budgetBefore);
            System.out.println("Rollback test passed: " + unchanged);
        }

        try {
            inv.orderCopies(bookA, 100);
            System.out.println("FAIL: Expected InsufficientBudgetException");
        } catch (InsufficientBudgetException e) {
            System.out.println("Budget guard test passed: " + inv.getBudget().equals(budgetBefore));
        }
    }
}