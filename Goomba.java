package tp1.logic.gameobjects;


import tp1.exceptions.ObjectParseException;
import tp1.exceptions.ActionParseException;
import tp1.exceptions.PositionParseException;
import tp1.logic.Action;
import tp1.logic.GameWorld;
import tp1.logic.Position;
import tp1.view.Messages;

public class Goomba extends MovingObject {
	
	
	public Goomba(GameWorld game, Position pos) {
		super(game, pos);
	}
	
	
	public Goomba() {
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
	
	public boolean receiveInteraction(Mario other) {
		if(other == null || this.isDead()) return false;
        
        return true;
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
	        	String objectText = String.join(" ", objWords);
	            throw new ObjectParseException(
	            	Messages.INVALID_OBJECT_POSITION.formatted("\"" + objectText + "\""), 
	            	e
	            );	        
	        }

	        // 2) Crear el objeto adecuado según el nombre
	        if(aux == null) return null;
	        
	        
	        //if(type.equals("g") || type.equals("goomba")) {
	        	Goomba result = new Goomba(game, aux);
	        	if (objWords.length == 2) { // Solo coordenadas + nombre objeto
		            
	        		
		            result.actiondir = result.defDir();
		            result.onDirectionChanged(result.actiondir);  // <-- actualiza icono / estado dirección
		            
		            return result;
		        }
	        	else if (objWords.length == 3) { // Coordenadas + nombre + (dirección o tamaño)

	                Integer dir = result.matchDirection(objWords[2]);
	                if (dir != null) {
	                    result.actiondir = dir;
	                    result.onDirectionChanged(result.actiondir);  // <-- icono según dir
	                    return result;
	                }
	               String objectText = String.join(" ", objWords);
	                
	                try {
	                	// Intentamos parsear como Acción general (UP, DOWN, STOP...)
						Action.parseAction(objWords[2]);
						
						// Si no falla, es conocida pero inválida para Goomba -> INVALID
		                throw new ObjectParseException(Messages.INVALID_DIRECTION.formatted("\"" + objectText + "\""));
		                
					} 
	                catch (ActionParseException e) {
						// Si falla, es totalmente desconocida (NORTH) -> UNKNOWN + Causa
			        	Throwable cause = new IllegalArgumentException(Messages.UNKNOWN_ACTION.formatted(objWords[2]));
			        	throw new ObjectParseException(
			                	Messages.UNKNOWN_DIRECTION.formatted("\"" + objectText + "\""), 
			                	cause
			                );
					}
		        }
	        	
	        	String objectText = String.join(" ", objWords);
	        	throw new ObjectParseException(Messages.INVALID_GAME_OBJECT + "\"" + objectText + "\"");
	        
	        	
	        //}
	    }
	    return null;
	}
	
	
	@Override
	public String toString() {
		String dirStr = getDir() == 1 ? "RIGHT": "LEFT";
		return posToString() + " Goomba " + dirStr;
	}
	
	
	
	//SETTERS Y GETTERS
	public int defDir() { 
		return -1;
	}

	@Override
	public String getIcon() { 
		if(isDead()) {
			return "";
		}
		return Messages.GOOMBA;
	}
	
	public String getShortcut() {
		return "G";
	}
	
	public String getName() {
		return "GOOMBA";
	}
	public boolean getBig() {return false;}

	@Override
	public void changeBig(boolean value) {}
	
	public int getDir() {
		return this.actiondir;
	}
	
	
	
	
	
	
	//NO HACEN NADA:
	@Override
	protected Boolean matchSize(String name) {return null;}

	@Override
	public Boolean matchAbierto(String name) {return null;}

	@Override
	protected void vaciar(boolean b) {}
}
