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
        initialbudget.setScale(2, RoundingMode.HALF_UP);
    }
    //getter for our private budget
    public BigDecimal GetBudget()
    {
        return budget;
    }

    //methods

    public boolean HasCopies(Map<Book,Integer> needed)
    {
        for(Map.Entry<Book,Integer> entry : needed.entrySet())
        {
            Book book = entry.getKey();
            int copiesRequested = entry.getValue();
            int copiesInStock = inventory.getOrDefault(book, 0);
            if(copiesRequested<copiesInStock)
            {
                return false; //not enough copies
            }
        }
        return true;

    }


    public void RemoveCopies(Map<Book,Integer> needed) throws InsufficientCopiesException
    { 
        if(!(HasCopies(needed)))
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

    public void AddCopies(Book book, int count)
    {
        

    }

    public void OrderCopies(Book book, int quantity)
    {//throws InsufficientBudgetException

    }

    public void AddIncome(BigDecimal amount)
    {
        if(amount!=null)
        {
            if(amount.compareTo(BigDecimal.ZERO)>=0)
            {
                budget = amount.add(budget);
            }
        } 
    }

    /*public int GetAvailableCopies(Book book)
    {
       
    }*/

    //made so others do not mess with the inventory itself but work with copy of it
    public Map<Book,Integer> getInverntorySnapshot()
    {
        return Map.copyOf(inventory);
    }



}
