package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

public class BorrowRequest extends LibraryRequest
{

    private static final BigDecimal SERVICE_FEE = new BigDecimal(2.00);
    private Book book;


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
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getRequiredCopies'");
    }

    @Override
    public BigDecimal getFee() {
        return SERVICE_FEE;
    }

    @Override
    public DeskType getDeskType() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getDeskType'");
    }

    @Override
    public String getRequestType() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getRequestType'");
    }

    @Override
    public void applyInventoryChange(InventoryManager inventory) throws InsufficientCopiesException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'applyInventoryChange'");
    }

    @Override
    public String getSummary() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getSummary'");
    }

    @Override
    public String toSaveString() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toSaveString'");
    }
    
}
