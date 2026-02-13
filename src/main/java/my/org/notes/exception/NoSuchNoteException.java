package my.org.notes.exception;

public class NoSuchNoteException extends RuntimeException{
    public NoSuchNoteException(String message) {
        super(message);
    }
}
