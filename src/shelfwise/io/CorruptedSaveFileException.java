package shelfwise.io;

public class CorruptedSaveFileException extends Exception {

    public CorruptedSaveFileException(String message) {
        super(message);
    }

    public CorruptedSaveFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
