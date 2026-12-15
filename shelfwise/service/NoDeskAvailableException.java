package shelfwise.service;

public class NoDeskAvailableException extends Exception {

    public NoDeskAvailableException(String message) {
        super(message);
    }
}
