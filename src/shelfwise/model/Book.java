package shelfwise.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;


public record Book(

    String isbn, 
    String title,
    String author,
    Genre genre,
    BigDecimal price
){
    public Book{
        Objects.requireNonNull(isbn, "ISBN cannot be null");
        if (isbn.isBlank()) 
        {  //because we use Hashmap we cannot let invali data in
            throw new IllegalArgumentException("ISBN cannot be blank!");
        }
        isbn = isbn.trim();
        Objects.requireNonNull(title, "Title cannot be null.");
        if (title.isBlank()) 
        { 
            throw new IllegalArgumentException("Title cannot be blank!");
        }
        title = title.trim();
        Objects.requireNonNull(author, "Author cannot be null.");
        if (author.isBlank()) 
        { 
            throw new IllegalArgumentException("Author cannot be blank!");
        }
        author = author.trim();

        Objects.requireNonNull(genre, "Genre cannot be null.");
        Objects.requireNonNull(price, "Price cannot be null.");
        if(price.compareTo(BigDecimal.ZERO)<0)
        {
            throw new IllegalArgumentException("Price cannot be negative!");
        }
        price = price.setScale(2, RoundingMode.HALF_UP); 
       /* rounding is needed to prevent errors when 2 books
       with same price but different amount of decimal places
       gets cleaned up and rounded up to prevent bugs 
       and make inputs much clear */
}
}
