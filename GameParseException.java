package tp1.exceptions;

public class GameParseException extends GameModelException {
    public GameParseException(String msg) {
        super(msg);
    }

	public GameParseException(String message, Throwable cause) {
		super(message, cause);
	}
}