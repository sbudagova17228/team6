package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class CourseReadingPackRequest extends LibraryRequest
{

    private static final BigDecimal PACK_FEE = new BigDecimal("5.00");
    private final List<Book> books;


    public CourseReadingPackRequest(String requestId, String memberName, List<Book> books) {
        super(requestId, memberName);
        Objects.requireNonNull(books, "Book cannot be null");
        if(books.isEmpty()){
            throw new IllegalArgumentException("Books cannot be empty, there should be at least one book");
        }
        for (Book book : books) {
            Objects.requireNonNull(book, "Book cannot be null");
        }
        this.books = List.copyOf(books);
    }

    public CourseReadingPackRequest(String requestId, String memberName, LocalDateTime createdAt, List<Book> books)
    {
        super(requestId, memberName,createdAt);
        Objects.requireNonNull(books, "Book cannot be null");
        if(books.isEmpty()){
            throw new IllegalArgumentException("Books cannot be empty, there should be at least one book");
        }
        for (Book book : books) {
            Objects.requireNonNull(book, "Book cannot be null");
        }
        this.books = List.copyOf(books);

    }

    public List<Book> getBooks()
    {
        return books;
    }


    @Override
    public Map<Book, Integer> getRequiredCopies() {
        Map<Book,Integer> required = new HashMap<>();
        for(Book book : books){
            required.merge(book, 1 , Integer::sum);
        }
        return Map.copyOf(required);
    }

    @Override
    public BigDecimal getFee() {
        return PACK_FEE;
    }

    @Override
    public DeskType getDeskType() {
        return DeskType.ACADEMIC_SERVICES;
    }

    @Override
    public String getRequestType() {
        return "READING_PACK";
    }

    @Override
    public void applyInventoryChange(InventoryManager inventory) throws InsufficientCopiesException {
        Objects.requireNonNull(inventory, "Inventory cannot be null");
        inventory.removeCopies(getRequiredCopies());
        
    }

    @Override
    public String getSummary() {
        String book_titles = books.stream().map(Book::title).collect(Collectors.joining(" , "));
        return "Course reading pack : " + book_titles;
    }

    @Override
    public String toSaveString() {
        String book_isbns = books.stream().map(Book::isbn).collect(Collectors.joining(" , "));
        return "REQUEST;READING_PACK;"+ get_requestId() + ";" + get_memberName() + ";" + book_isbns;
    }
    
}
