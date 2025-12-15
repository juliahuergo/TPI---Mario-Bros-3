package tp1.logic.gameobjects;

import tp1.exceptions.ObjectParseException;
import tp1.logic.Game;
import tp1.view.Messages;
import tp1.logic.GameWorld;
import tp1.logic.Position;

public abstract class MovingObject extends GameObject {
	
	protected int actiondir;
	protected boolean falling = false;
	protected boolean stopped = false;
	protected boolean semistopped = false; //hit a wall and changed directions
	
	public MovingObject(GameWorld game, Position pos) {
		super(game, pos);
	    this.actiondir = defDir();        
	    onDirectionChanged(this.actiondir);
	} 
	

	
	
	
	protected Integer matchDirection(String name) {
		if( getDirShortCutL().equalsIgnoreCase(name) || 
			   getDirNameL().equalsIgnoreCase(name)) 
			return -1;
		else if(getDirShortCutR().equalsIgnoreCase(name) || 
				   getDirNameR().equalsIgnoreCase(name))
			return 1;
		return null;
	}



	
	public void update() {
	    if (!stopped) {
	    	
	    	//PROBAMOS A CAER UNA CASILLA
	        this.falling = false;
	        Position below = this.add(1, 0);

	        if (this.pos.getRow() == game.DIM_Y - 1) {
	            this.die();
	            return;
	        }

	        if (!Land.getIcon2().equals(game.positionToString(below.getCol(), below.getRow()))
	        		&& !Messages.BOX.equals(game.positionToString(below.getCol(), below.getRow()))
	        		&& !Messages.EMPTY_BOX.equals(game.positionToString(below.getCol(), below.getRow()))) {
	            this.falling = true;
	            this.pos = below;
	            game.doInteraction(this);
	            return;
	        }

	        //SI NO: NOS MOVEMOS A LA IZDA/DCHA DEPENDIENDO DEL OBJETO QUE SEA
	        Position movido = this.add(0, this.actiondir);

	        boolean canMove =
	                game.dentroDeTablero(movido) &&
	                movido.getCol() >= 0 && movido.getCol() < game.DIM_X &&
	                !Land.getIcon2().equals(game.positionToString(movido.getCol(), movido.getRow()));
	        
	        //SI CHOCAMOS, CAMBIAMOS DE DIRECCIONES Y ESTAMOS EN SEMISTOPPED (ESPERAMOS AL SIGUIENTE TURNO PARA MOVERNOS)
	        if (!canMove) {
	        	this.actiondir *= -1; //CAMBIO
	        	onDirectionChanged(this.actiondir); //CAMBIO
	            //this.semistopped = true;
	        } 
	        //SI NO CHOCA, NOS MOVEMOS
	        else {
	            this.pos = movido;
	        }
	        //CAMBIO
	        //this.semistopped = false;
	    game.doInteraction(this);
	    }
	}
	
	
	
	
	//SETTERS Y GETTERS
	public String getDirShortCutL() {
		return "L";
	}
	
	public String getDirNameL() {
		return "LEFT";
	}
	
	
	public String getDirShortCutR() {
		return "R";
	}
	
	public String getDirNameR() {
		return "RIGHT";
	}
	
	
	
	//NO HACEN NADA: 
	public abstract void changeBig(boolean value);
	
    public MovingObject() {	};

	protected void onDirectionChanged(int newDir) {}
	
	public abstract int getDir();
	
	protected abstract Boolean matchSize(String name);

	public abstract MovingObject parse(String[] objWords) throws ObjectParseException;

	public abstract int defDir();
}
