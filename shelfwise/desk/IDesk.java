package shelfwise.desk;

import shelfwise.model.InsufficientCopiesException;
import shelfwise.model.InventoryManager;
import shelfwise.model.LibraryRequest;

public interface IDesk {
    boolean canHandle(LibraryRequest request);

    void handle(LibraryRequest req, InventoryManager inv) throws InsufficientCopiesException;
    
}
