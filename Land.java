package tp1.logic.gameobjects;

import tp1.exceptions.ObjectParseException;
import tp1.logic.Game;
import tp1.logic.Position;
import tp1.view.Messages;

public class Land extends GameObject {
	private Position pos;
	
	public Land(Game game, Position pos) {
		super(game, pos);
	}
	
	public Land() {
		super();
	}

	

	@Override
	public boolean interactWith(GameItem other) {
	     return false;
	}
	
	
	
	@Override 
	public String toString() {
		return posToString() + " Land";
	}
	
	

	public GameObject parse(String[] objWords) throws ObjectParseException {
	    String objectText = String.join(" ", objWords); 

	    if(!matchObjectName(objWords[1]))
	        return null;

	    if(objWords.length != 2) {
	        throw new ObjectParseException(
	            Messages.INVALID_GAME_OBJECT + "\"" + objectText + "\"");
	    }

	    return super.parse(objWords);
	}
	
	
	
	
	
	//SETTERS Y GETTERS
	@Override
	public boolean isSolid() {
		return true;
	}
	
	public String getShortcut() {
		return "L";
	}
	
	public String getName() {
		return "LAND";
	}
	
	
	@Override
	public String getIcon() {
		return Messages.LAND;
	}
	
	public static String getIcon2() {
		return Messages.LAND;
	}
	

	
	
	
	
	//NO HACEN NADA
	@Override
	public void update() {}

	@Override
	public int getDir() {return -2;}
	
	public boolean getBig() {return false;}

	@Override
	public Boolean matchAbierto(String name) {return null;}

	@Override
	protected void vaciar(boolean b) {}
	
	
}
