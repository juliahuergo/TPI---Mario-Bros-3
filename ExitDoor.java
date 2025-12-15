package tp1.logic.gameobjects;
import tp1.exceptions.ObjectParseException;
import tp1.logic.Action;
import tp1.logic.Game;
import tp1.logic.Position;
import tp1.view.Messages;
public class ExitDoor extends GameObject {
	
	
	public ExitDoor(Game game, Position pos) {
		super(game, pos);
	}
	
	public ExitDoor() {
		super();
	}
	

	@Override
	public boolean interactWith(GameItem other) {
		if(!other.isAlive()) return false;
		boolean canInteract = other.isInPosition(this.pos);
	     if (canInteract) {
	    	 other.receiveInteraction(this);
	     }
	     return canInteract;
	}

	
	
	@Override
	public boolean receiveInteraction(Mario obj) {
		game.marioExited(); 
		return true;
	}
	
	@Override
	public GameObject parse(String[] objWords) throws ObjectParseException {

	    if (!matchObjectName(objWords[1])) {
	        return null;
	    }

	    if (objWords.length != 2) {
	        return null;
	    }

	    return super.parse(objWords);
	}

	//SETTERS Y GETTERS
	@Override
	public String toString() {
	    return posToString() + " ExitDoor";
	}

	public String getShortcut() {
		return "ED";
	}
	
	public String getName() {
		return "EXITDOOR";
	}
	
	@Override
	public String getIcon() { //antes static
		return Messages.EXIT_DOOR;
	}
	
	
	//NO HACEN NADA: 
	@Override
	public void update() {}
	@Override
	public int getDir() {return 0;}
	
	public boolean getBig() {return false;}

	@Override
	public Boolean matchAbierto(String name) {return null;}

	@Override
	protected void vaciar(boolean b) {}

}