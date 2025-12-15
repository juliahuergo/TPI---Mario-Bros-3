package tp1.logic;

import tp1.exceptions.ActionParseException;
import tp1.view.Messages;

public enum Action {
	LEFT(-1,0), RIGHT(1,0), DOWN(0,1), UP(0,-1), STOP(0,0);	
	private int x;
	private int y;
	
	private Action(int x, int y) {
		this.x=x;
		this.y=y;
	}

	
	
	public static Action parseAction(String word) throws ActionParseException {

	    if (word == null || word.isBlank()) {
	        throw new ActionParseException(Messages.UNKNOWN_ACTION.formatted("\"" + word + "\""));
	    }

	    word = word.toLowerCase();

	    // --- SOLO DOWN acepta prefijos ---
	    if (word.startsWith("d")) {
	        // Aceptamos cualquier string que empiece por d (d, down, downn, dxxx, etc.)
	        return Action.DOWN;
	    }

	    // --- El resto debe coincidir EXACTAMENTE ---
	    if (word.equals("r") || word.equals("right"))
	        return Action.RIGHT;

	    if (word.equals("l") || word.equals("left"))
	        return Action.LEFT;

	    if (word.equals("u") || word.equals("up"))
	        return Action.UP;

	    if (word.equals("s") || word.equals("stop"))
	        return Action.STOP;

	    // Nada coincide → error
	    throw new ActionParseException(Messages.UNKNOWN_ACTION.formatted("\"" + word + "\""));
	}
	
	//GETTERS
	public int getX() {
		return x;
	}

	public int getY() {
		return y;
	}

}
