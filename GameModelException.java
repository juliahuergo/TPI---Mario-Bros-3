package tp1.exceptions;

import java.io.IOException;

public class GameModelException extends Exception {
	
	public GameModelException(String message) {
		super(message);
	}

	public GameModelException(String string, Throwable cause) {
		super(string, cause);
	}
}

