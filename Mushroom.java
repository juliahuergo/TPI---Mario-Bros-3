package tp1.logic.gameobjects;

import tp1.exceptions.ObjectParseException;
import tp1.exceptions.PositionParseException;
import tp1.logic.Action;
import tp1.logic.Game;
import tp1.logic.GameWorld;
import tp1.logic.Position;
import tp1.view.Messages;

public class Mushroom extends MovingObject {
	
	private int dirCol = 1;
	
	public Mushroom(GameWorld game, Position position) {
		super(game, position);
		this.semistopped = false;
	}

	public Mushroom() {
		super();
	}
	
	
	
	
	@Override
	public String toString() {
	    String dirStr = dirCol == 1 ? "RIGHT" : "LEFT";
	    return posToString() + " Mushroom" + " " + dirStr;
	}

	
	@Override
	public MovingObject parse(String[] objWords) throws ObjectParseException {
		String type = objWords[1].toLowerCase();
	    if (objWords.length >= 2 && matchObjectName(objWords[1])) {
	    	
	    	//PARSEAMOS POSICIÓN
	        Position aux;
	        try {
	            aux = Position.parse(objWords[0]);   // puede lanzar PositionParseException
	        } catch (PositionParseException e) {
	            // Lo convertimos en ObjectParseException (fallo al parsear el objeto)
	            throw new ObjectParseException(e.getMessage());
	        }

	        // 2) Crear el objeto adecuado según el nombre
	        if(aux == null) return null;
	        
	        if(type.equals("mu") || type.equals("mushroom")) {
	        	Mushroom result = new Mushroom(game, aux);
	        	if (objWords.length == 2) {
		            // Solo coordenadas + nombre objeto
	        		
		            result.actiondir = result.defDir();
		            result.onDirectionChanged(result.actiondir);  // <-- actualiza icono / estado dirección
		            
		            return result;
		        }
	        	else if (objWords.length == 3) {
		            // Coordenadas + nombre + (dirección o tamaño)

	                Integer dir = result.matchDirection(objWords[2]);
	                if (dir != null) {
	                    result.actiondir = dir;
	                    result.onDirectionChanged(result.actiondir);  // <-- icono según dir
	                    return result;
	                }
	                // Si no coincide dirección -> entrada inválida
	                return null;            
		            
		        }
	        }
	    }
	    return null;
	}
	
	


	@Override
	public boolean interactWith(GameItem other) {
		//SÓLO CON MARIO
		if(!other.isAlive()) return false;
		Position aux = this.pos.add(1,0);
		boolean canInteract = other.isInPosition(this.pos) || other.isInPosition(aux);
	     if (canInteract) {
	          other.receiveInteraction(this);
	     }
	     return canInteract;
	}
	
	public boolean receiveInteraction(Mario other) {
        return true;
	}




	
	
	//SETTERS Y GETTERS

	public int getDir() {
		return this.actiondir;
	}
	
	@Override
	protected void onDirectionChanged(int newDir) {
		this.dirCol = newDir;
	}
	

	@Override
	public int defDir() { //inicialmente a la derecha
		Position aux = this.getPos().add(0, 1);
		
		if(this.game != null && !Land.getIcon2().equals(game.positionToString(aux.getRow(), aux.getCol())))
			return 1;
		else
			return -1;
	}
	public String getShortcut() {
		return "MU";
	}
	 
	public String getName() {
		return "MUSHROOM";
	}
	
	@Override
	public String getIcon() { //antes static
		return Messages.MUSHROOM;
	}
	
	
	
	
	
	//NO HACEN NADA
	@Override
	protected Boolean matchSize(String name) {return null;}

	@Override
	public Boolean matchAbierto(String name) {return null;}

	@Override
	protected void vaciar(boolean b) {}
	

	@Override
	public boolean getBig() {return false;}


	@Override
	public void changeBig(boolean value) {}

	
	

}
