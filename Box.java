package tp1.logic.gameobjects;

import tp1.exceptions.ObjectParseException;
import tp1.logic.Game;
import tp1.logic.Position;
import tp1.view.Messages;

public class Box extends GameObject {
	
	private boolean vacia = false;
	
	public Box(Game game, Position position) {
		super(game,position);
	}
	
	public Box() {
		super();
	}
	
	
	@Override
	public String toString() {
	    String state = vacia ? "Empty" : "Full"; // depende de tu implementación
	    return posToString() + " Box " + state;
	}
	
	@Override
	public GameObject parse(String[] objWords) throws ObjectParseException {

	    String objText = String.join(" ", objWords);

	    if (objWords.length < 2 || !matchObjectName(objWords[1])) {
	        return null;
	    }

	    GameObject base = super.parse(objWords);
	    if (base == null) return null;

	    Box result = (Box) base;


	    if (objWords.length == 2) {
	        result.vaciar(false);  // cerrada
	        return result;
	    }


	    if (objWords.length == 3) {
	        Boolean abierto = result.matchAbierto(objWords[2]); 
	        if (abierto != null) {
	            result.vaciar(!abierto);  // open → vacía(false), closed → vacía(true)
	            return result;
	        }
	        throw new ObjectParseException(
	                Messages.INVALID_BOX_STATUS.formatted("\"" + objText + "\"")
	        );
	    }

	    throw new ObjectParseException(
	            Messages.INVALID_GAME_OBJECT + "\"" + objText + "\""
	    );
	}

	
	public Boolean matchAbierto(String name) {
		if(getShortcutA().equalsIgnoreCase(name) ||
				getNameA().equalsIgnoreCase(name))
			return true;
		else if(getShortcutC().equalsIgnoreCase(name) ||
				getNameC().equalsIgnoreCase(name))
			return false;
		return null;
	}
	
	
	@Override
	public String getIcon() { //antes static
		if(!this.vacia)
		 	return Messages.BOX;
		else
			return Messages.EMPTY_BOX;
	}

	@Override
	public boolean interactWith(GameItem other) { //Solo interactua con mario, con el resto hace como el land 
			if(!other.isAlive()) return false;
			boolean canInteract = other.isInPosition(this.pos);
		     if (canInteract) {
		          other.receiveInteraction(this);
		     }
		     return canInteract;
	}
	
	
	public boolean receiveInteraction(Mario obj) {

	    if (this.vacia) return false;

	    Position mushroomPos = new Position(this.pos.getRow() - 2, this.pos.getCol());
	    game.addMushroom(mushroomPos);

	    int newRow;
	    if (obj.getBig()) {
	        newRow = this.pos.getRow() + 2;
	    } else {
	        newRow = this.pos.getRow() + 1;
	    }
	    obj.setPos(new Position(newRow, this.pos.getCol()));

	    game.addPoints(50);
	    this.vacia = true;
	    return true;
	}

	
	//SETTERS Y GETTERS
		public void vaciar(boolean value) {
			this.vacia = value;
		}
		
		public String getShortcut() {
			return "B";
		}
		
		public String getName() {
			return "BOX";
		}
		
		public String getShortcutA() {
			return "F";
		}
		
		public String getNameA() {
			return "FULL";
		}
		
		public String getShortcutC() {
			return "E";
		}
		
		public String getNameC() {
			return "EMPTY";
		}

		@Override
		public boolean isSolid() {
			return true;
		}
		
		
		//NO HACEN NADA: 
		@Override
		public boolean getBig() {return false;}

		@Override
		public void update() {}

		@Override
		public int getDir() {return 0;}

}