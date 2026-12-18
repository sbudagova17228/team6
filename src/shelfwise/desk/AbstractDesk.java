package shelfwise.desk;

import shelfwise.model.DeskType;
import java.util.Objects;
import shelfwise.model.InsufficientCopiesException;
import shelfwise.model.InventoryManager;
import shelfwise.model.LibraryRequest;


public abstract class AbstractDesk implements IDesk 
{
    private final DeskType requestedType;

    public AbstractDesk(DeskType requestedType)
    {
        Objects.requireNonNull(requestedType, "Requested desk cannot be null");
        this.requestedType = requestedType;
    }

    public DeskType getRDeskType(){
        return requestedType;
    }

    @Override
    public boolean canHandle(LibraryRequest req)
    {
        return req != null && req.getDeskType() == requestedType;
    }
    @Override
    public void handle(LibraryRequest req, InventoryManager inv) throws InsufficientCopiesException
    {
        Objects.requireNonNull(req,"Request cannot be null");
        Objects.requireNonNull(inv,"Inventory cannot be null");

        if(!canHandle(req))
        {
            throw new IllegalArgumentException(getClass().getSimpleName() + " cannot handle "+ req.getRequestType() + " requests");
        }

        req.applyInventoryChange(inv);
        inv.addIncome(req.getFee());



    }
    
}
