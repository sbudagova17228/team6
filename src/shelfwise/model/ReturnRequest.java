package shelfwise.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

public class ReturnRequest extends LibraryRequest
{
    private static final BigDecimal LATE_FEE = new BigDecimal("0.50");
    private final int late_days;
    private final Book book;


    public ReturnRequest(String requestId, String memberName, Book book, int late_days) {
        super(requestId, memberName);
        Objects.requireNonNull(book, "Book cannot be null");
        this.book = book;
        if(late_days<0){throw new IllegalArgumentException("Days cannot be negative");}
        this.late_days=late_days;
    }

    public ReturnRequest(String requestId, String memberName, LocalDateTime createdAt, Book book, int late_days)
    {
        super(requestId, memberName,createdAt);
        Objects.requireNonNull(book, "Book cannot be null");
        this.book = book;
        if(late_days<0){throw new IllegalArgumentException("Days cannot be negative");}
        this.late_days=late_days;

    }
    public ReturnRequest(String requestId, String memberName, Book book) {
        this(requestId, memberName, book, 0);
    }

    public Book getBook()
    {
        return book;
    }

    public int getLateDays()
    {
        return late_days;
    }

    @Override
    public Map<Book, Integer> getRequiredCopies() {
        return Map.of();
    }

    @Override
    public BigDecimal getFee() {
        return LATE_FEE.multiply(BigDecimal.valueOf(late_days)).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public DeskType getDeskType() {
        return DeskType.CIRCULATION;
    }

    @Override
    public String getRequestType() {
        return "RETURN";
    }

    @Override
    public void applyInventoryChange(InventoryManager inventory) throws InsufficientCopiesException {
        Objects.requireNonNull(inventory, "Inventory cannot be null");
        inventory.addCopies(book, 1);
        
    }

    @Override
    public String getSummary() {
        if(late_days>0){
            return "Return '" + book.title()+"' " + late_days + " days late";
        }
        return "Return '" + book.title()+"'";
    }

    @Override
    public String toSaveString() {
        return "REQUEST;RETURN;"+ get_requestId() + ";" + get_memberName() + ";" + book.isbn() + ";" + late_days;
    }
    
}
