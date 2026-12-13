package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

public class BorrowRequest extends LibraryRequest
{

    private static final BigDecimal SERVICE_FEE = new BigDecimal("2.00");
    private final Book book;


    public BorrowRequest(String requestId, String memberName, Book book) {
        super(requestId, memberName);
        Objects.requireNonNull(book, "Book cannot be null");
        this.book = book;
    }

    public BorrowRequest(String requestId, String memberName, LocalDateTime createdAt, Book book)
    {
        super(requestId, memberName,createdAt);
        Objects.requireNonNull(book, "Book cannot be null");
        this.book = book;

    }

    public Book getBook()
    {
        return book;
    }


    @Override
    public Map<Book, Integer> getRequiredCopies() {
        return Map.of(book, 1);
    }

    @Override
    public BigDecimal getFee() {
        return SERVICE_FEE;
    }

    @Override
    public DeskType getDeskType() {
        return DeskType.CIRCULATION;
    }

    @Override
    public String getRequestType() {
        return "BORROW";
    }

    @Override
    public void applyInventoryChange(InventoryManager inventory) throws InsufficientCopiesException {
        Objects.requireNonNull(inventory, "Inventory cannot be null");
        inventory.removeCopies(getRequiredCopies());
        
    }

    @Override
    public String getSummary() {
        return "Borrow '" + book.title()+"'";
    }

    @Override
    public String toSaveString() {
        return "REQUEST;BORROW;"+ get_requestId() + ";" + get_memberName() + ";" + book.isbn();
    }
    
}
