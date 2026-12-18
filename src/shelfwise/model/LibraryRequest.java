package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

public abstract class LibraryRequest 
{
    private   final String requestId;
    private  final String memberName;
    private  final LocalDateTime createdAt;

    public LibraryRequest(String requestId, String memberName, LocalDateTime createdAt)
    {
        Objects.requireNonNull(requestId, "Request ID cannot be null");
        if(requestId.isBlank())
        {
            throw new IllegalArgumentException("Request ID cannot be blank");
        }
        this.requestId= requestId.trim();
        Objects.requireNonNull(memberName, "Member name cannot be null");
        if(memberName.isBlank())
        {
            throw new IllegalArgumentException("Member name cannot be blank");
        }
        this.memberName= memberName.trim();
        this.createdAt = (createdAt != null) ? createdAt : LocalDateTime.now();
    }

    public LibraryRequest(String requestId, String memberName)
    {
        this(requestId, memberName, LocalDateTime.now());
    }

    public String get_requestId()
    {
        return requestId;
    }

    public String get_memberName()
    {
        return memberName;
    }

    public LocalDateTime get_createdAt()
    {
        return createdAt;
    }

    // 1. Returns the books and quantities needed from stock (e.g., {Clean Code=1})
    public abstract Map<Book, Integer> getRequiredCopies();

    // 2. Returns the service fee or late fine to add to the library budget
    public abstract BigDecimal getFee();

    // 3. Tells desks which department handles this request (avoids instanceof!)
    public abstract DeskType getDeskType();

    // 4. Returns "BORROW", "RETURN", "RESERVATION", or "READING_PACK" for stats & save files
    public abstract String getRequestType();

    // 5. Polymorphically updates stock (Borrow/Reserve remove copies; Return adds 1 copy)
    public abstract void applyInventoryChange(InventoryManager inventory) throws InsufficientCopiesException;

    // 6. Returns a readable description for the queue & log (e.g., "Borrow 'Clean Code'")
    public abstract String getSummary();

    // 7. Formats this request as a single line for Member 3's library_save.txt
    public abstract String toSaveString();

}
