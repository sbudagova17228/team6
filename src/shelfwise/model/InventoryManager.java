package shelfwise.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class InventoryManager {
    private BigDecimal budget;
    private final Map<Book, Integer> inventory = new HashMap<>();

    //constructor

    public InventoryManager(BigDecimal initialbudget)
    {
        Objects.requireNonNull(initialbudget, "Budget cannot be null");
        if(initialbudget.compareTo(BigDecimal.ZERO)<0){
            throw new IllegalArgumentException("Budget cannot be negative");
        }
        this.budget = initialbudget.setScale(2, RoundingMode.HALF_UP);
    }
    //getter for our private budget
    public BigDecimal GetBudget()
    {
        return budget;
    }

    public BigDecimal getBudget()
    {
        return budget;
    }

    //methods

    public boolean hasCopies(Map<Book,Integer> needed)
    {
        Objects.requireNonNull(needed, "Needed copies cannot be null");
        for(Map.Entry<Book,Integer> entry : needed.entrySet())
        {
            Book book = entry.getKey();
            Integer requestedCopies = entry.getValue();
            if(book == null) {
                throw new IllegalArgumentException("Book cannot be null");
            }
            if(requestedCopies == null) {
                throw new IllegalArgumentException("Copies requested cannot be null");
            }
            int copiesRequested = requestedCopies;
            if(copiesRequested < 0) {
                throw new IllegalArgumentException("Copies requested cannot be negative");
            }
            int copiesInStock = inventory.getOrDefault(book, 0);
            if(copiesRequested>copiesInStock)
            {
                return false; //not enough copies
            }
        }
        return true;

    }


    public void removeCopies(Map<Book,Integer> needed) throws InsufficientCopiesException
    { 
        if(!(hasCopies(needed)))
        {
            throw new InsufficientCopiesException("not enough copies to fullfill your request.");
        }
        for(Map.Entry<Book, Integer> entry: needed.entrySet())
        {
            Book book = entry.getKey();
            int quantityRemoved = entry.getValue();
            int quantityExists = inventory.getOrDefault(book, 0);
            inventory.put(book, quantityExists-quantityRemoved);
        }
            
    }

    public void addCopies(Book book, int count)
    {
        Objects.requireNonNull(book, "Book cannot be empty");
        if(count <= 0)
        {
            throw new IllegalArgumentException("Count must be positive!");
        }
        else 
        {
            inventory.merge(book, count, Integer:: sum);
        }
    }

    public void orderCopies(Book book, int quantity) throws InsufficientBudgetException
    {
        Objects.requireNonNull(book, "Which book do you plan to order?");
        if(quantity<=0)
        {
            throw new IllegalArgumentException("Quantity must be positive!");
        }
        BigDecimal totalcost =  book.price().multiply(BigDecimal.valueOf(quantity));
        if(budget.compareTo(totalcost) < 0)
        {
            throw new InsufficientBudgetException("Not enough money to fullfill your request");
        }
        budget = budget.subtract(totalcost);
        addCopies(book, quantity);
    }

    public void addIncome(BigDecimal amount)
    {
        if(amount!=null)
        {
            if(amount.compareTo(BigDecimal.ZERO)>=0)
            {
                budget = budget.add(amount);
            }
        } 
    }

    public int GetAvailableCopies(Book book)
    {
        return inventory.getOrDefault(book,0);
       
    }

    public int getAvailableCopies(Book book)
    {
        return GetAvailableCopies(book);
    }

    public Map<Book,Integer> getInverntorySnapshot()
    {
        return Map.copyOf(inventory); //unmodifiable version of inventory, work with this
    }

    public Map<Book,Integer> getInventorySnapshot()
    {
        return getInverntorySnapshot();
    }

    public void restoreState(Map<Book,Integer> newInventory, BigDecimal newBudget)
    {
        Objects.requireNonNull(newInventory, "Inventory cannot be null!");
        Objects.requireNonNull(newBudget, "Budget cannot be null!");
        if(newBudget.compareTo(BigDecimal.ZERO) <0)
        {
            throw new IllegalArgumentException("Budget cannot be negative!");
        }

        for(Map.Entry<Book,Integer> entry : newInventory.entrySet())
        {
            Book book = entry.getKey();
            Integer copies = entry.getValue();
            if(!(book != null))
            {
                throw new IllegalArgumentException("Book cannot be null");
            }
            else if(copies == null || copies < 0)
            {
                throw new IllegalArgumentException("Copies cannot be null or negative");
            }
        }
        inventory.clear();
        inventory.putAll(newInventory);
        budget = newBudget.setScale(2, RoundingMode.HALF_UP);

    }

    //sample data i generated for running tests
    public static InventoryManager createDefault() {
    InventoryManager manager = new InventoryManager(new BigDecimal("300.00"));

    Book b1 = new Book("978-0132350884", "Clean Code", "Robert C. Martin", Genre.COMPUTER_SCIENCE, new BigDecimal("42.00"));
    Book b2 = new Book("978-0134685991", "Effective Java", "Joshua Bloch", Genre.COMPUTER_SCIENCE, new BigDecimal("48.00"));
    Book b3 = new Book("978-0374533557", "Thinking, Fast and Slow", "Daniel Kahneman", Genre.PSYCHOLOGY, new BigDecimal("18.50"));
    Book b4 = new Book("978-0062316097", "Sapiens", "Yuval Noah Harari", Genre.HISTORY, new BigDecimal("22.00"));
    Book b5 = new Book("978-0441172719", "Dune", "Frank Herbert", Genre.FICTION, new BigDecimal("16.00"));
    Book b6 = new Book("978-0525559474", "The Midnight Library", "Matt Haig", Genre.LITERATURE, new BigDecimal("15.00"));

    manager.addCopies(b1, 3);
    manager.addCopies(b2, 2);
    manager.addCopies(b3, 4);
    manager.addCopies(b4, 2);
    manager.addCopies(b5, 5);
    manager.addCopies(b6, 1);

    return manager;
}

}
