package shelfwise.model;

public class InsufficientCopiesException extends Exception {

    public InsufficientCopiesException(String message){
        super(message);
    }    
}
