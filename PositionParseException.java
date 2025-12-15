package tp1.exceptions;

public class PositionParseException extends GameParseException {
    public PositionParseException(String msg, Throwable cause) {
        super(msg, cause);
    }

    public PositionParseException(String msg) {
        super(msg);
    }
}
