package shelfwise.model;

import java.math.BigDecimal;
import java.util.Map;

public class CourseReadingPackRequest extends LibraryRequest
{

    @Override
    public Map<Book, Integer> getRequiredCopies() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getRequiredCopies'");
    }

    @Override
    public BigDecimal getFee() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getFee'");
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
