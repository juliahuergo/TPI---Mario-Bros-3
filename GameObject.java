package tp1.logic.gameobjects;

import tp1.exceptions.ObjectParseException;
import tp1.exceptions.PositionParseException;
import tp1.logic.Action;
import tp1.logic.GameWorld;
import tp1.logic.Position;
import tp1.view.Messages;

public abstract class GameObject implements GameItem { 

	protected Position pos;
	protected boolean dead;
	protected GameWorld game; 

	
	public GameObject(GameWorld game, Position pos) {
		this.dead = false;
		this.pos = pos;
		this.game = game;
	}
	
	public GameObject(){};
	
	
	public Position add(int toRow, int toCol) {
		return new Position(this.pos.getRow() + toRow, this.pos.getCol() + toCol);
	}
	
	
	public boolean isInPosition(Position p) {
		if(this.isAlive() && this.getBig()) {
			return p != null && 
					this.pos!= null && 
					((p.getRow() == this.pos.getRow() && p.getCol() == this.pos.getCol()) || 
							(p.getRow() == this.pos.getRow() - 1 && p.getCol() == this.pos.getCol()));
		}
		return p != null && this.pos!= null && p.getRow() == this.pos.getRow() && p.getCol() == this.pos.getCol();
	}
 	
	
	
    public void init(GameWorld game) {
        this.game = game;
    }
	
	
	
	protected boolean matchObjectName(String name) {
	    if (name == null) return false;

	    String n = name.trim().toLowerCase();
	    String shortcut = getShortcut().toLowerCase();
	    String fullName = getName().toLowerCase();

	    if (n.equals(shortcut)) return true;

	    return fullName.startsWith(n);
	}
	
	
	public GameObject parse(String[] objWords) throws ObjectParseException {
	    String objectText = String.join(" ", objWords);

	    if (objWords.length >= 2 && matchObjectName(objWords[1])) {

	        Position pos;
	        try {
	            pos = Position.parse(objWords[0]); 
	        }
	        catch (PositionParseException e) {
	            throw new ObjectParseException(Messages.INVALID_OBJECT_POSITION.formatted("\"" + objectText + "\""),e);
	        }

	        GameObject result = createGameObjectFromName(objWords[1]);
	        if (result == null) return null;

	        result.pos = pos;


	        return result;
	    }
	    throw new ObjectParseException(Messages.INVALID_GAME_OBJECT + "\"" + objectText + "\"");
	}


	protected static GameObject createGameObjectFromName(String name) {
	    if (name == null) return null;

	    String n = name.trim().toLowerCase();

	    if ("land".startsWith(n)) {
	        return new Land();
	    } else if ("exitdoor".startsWith(n)|| "ed".equals(n)) {
	        return new ExitDoor();
	    } else if ("box".startsWith(n)) {
	        return new Box();
	    }

	    return null;
	}
	
	
	protected String posToString() {
		return "(" + pos.getRow() + "," + pos.getCol() + ")";
 	}
	
	
	
	//SETTERS Y GETTERS:
	public int getRow() {
		return pos.getRow();
	}
	public int getCol() {
		return pos.getCol();
	}
	
	public Position getPos() {
		return new Position(pos.getRow(), pos.getCol());
	}
	
	
	public boolean isAlive() {
		return !dead;
	}
	
	public void die() {
		dead = true;
	}
	
	public void setDead() {dead = true;}
	
	public boolean isDead() {
		return this.dead;
	}
	
	
	
	//NO HACEN NADA:
	public abstract String toString();
	protected abstract void vaciar(boolean b);
	public void updateFirst() {}
	
	public abstract String getIcon();
	
	
	public abstract void update();
	public void addFirst() {};
	
	public void addAction(Action act) {};
	
	public boolean move(Action act) { return false;}
	public abstract boolean getBig();
	public abstract String getShortcut();
	public abstract String getName();
	public abstract int getDir();
	
}
