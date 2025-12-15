package tp1.logic.gameobjects;

import tp1.logic.GameWorld;
import tp1.logic.Position;
import tp1.view.Messages;
import tp1.exceptions.ActionParseException;
import tp1.exceptions.ObjectParseException;
import tp1.exceptions.PositionParseException;
import tp1.logic.Action;
import tp1.logic.ActionList;

public class Mario extends MovingObject  {
	
	private int stompedThisAction = 0;
	private boolean big = true;
	private int dirCol = 1;
	private ActionList actions;
	private boolean movedByActions = false;
	private Position lastDamagePos = null;


	
	public Mario() {
		super();
		this.actions = new ActionList();
	}
	
	
	public Mario(GameWorld game, Position pos) {
		super(game, pos);
		this.actions  = new ActionList();
	}
	
	
	@Override
	public boolean interactWith(GameItem other) {
		if(!other.isAlive() || !this.isAlive()) return false;
		
		boolean canInteract = other.isInPosition(this.pos)
				|| (this.big && other.isInPosition(this.pos.add(-1, 0)));
		
	     if (canInteract) {
	    	 other.receiveInteraction(this);
	     }
	     return canInteract;
	}

	

	@Override
	public boolean receiveInteraction(ExitDoor obj) {
		if(!obj.isAlive()) return false;
		this.game.marioExited();
		return true;
	}

	
	@Override
	public boolean receiveInteraction(Goomba obj) {		
		if(obj.isDead()) return false;		

		if(this.falling) {
	        if (this.stompedThisAction >= 2 && !this.big) {
	            return false;
	        }
	        else if(this.stompedThisAction >= 3 && this.big) {
	        	return false;
	        }
			//obj.receiveInteraction(this);
        	obj.die();
        	this.stompedThisAction++; 
        	game.addPoints(100);
		}
		else {
			if(this.big || this.stopped) {
				changeBig(false);
				//obj.receiveInteraction(this);
				game.addPoints(100);
			}
			else {
				this.dead = true;
				//obj.receiveInteraction(this);
				game.minusLives();
				game.reset(null);
				game.setReset(true); 
				game.addPoints(100);
			}
		}
		obj.die();
		
		return true;
	}



	public boolean receiveInteraction(Mushroom obj) {
		if(!this.getBig()) {
			this.changeBig(true);
		}
		obj.die();
		return true;
	}
	
	
	@Override
	public String toString() {
		String dirStr = dirCol == 1 ? "RIGHT": "LEFT";
		String sizeStr = big ? "Big": "Small";
		return posToString() + " Mario " + dirStr + " " + sizeStr;
	}
	
	@Override
	public MovingObject parse(String[] objWords) throws ObjectParseException {

	    String type = objWords[1].toLowerCase();
	    String objectText = String.join(" ", objWords);

	    if (objWords.length >= 2 && matchObjectName(objWords[1])) {


	        if (objWords.length < 2 || objWords.length > 4) {
	            throw new ObjectParseException(
	                Messages.INVALID_GAME_OBJECT + "\"" + objectText + "\"");
	        }

	        Position aux;
	        try {
	            aux = Position.parse(objWords[0]);
	        }
	        catch (PositionParseException e) {
	            throw new ObjectParseException(
	                Messages.INVALID_OBJECT_POSITION.formatted("\"" + objectText + "\""),
	                e
	            );
	        }

	        if (aux == null) return null;

	        if (type.equals("m") || type.equals("mario")) {
	            Mario result = new Mario(game, aux);

	            if (objWords.length == 2) {
	                result.actiondir = result.defDir();
	                result.onDirectionChanged(result.actiondir);
	                return result;
	            }

	            if (objWords.length == 3) {
	                Integer dir = result.matchDirection(objWords[2]);
	                if (dir != null) {
	                    result.actiondir = dir;
	                    result.onDirectionChanged(result.actiondir);
	                    result.changeBig(true);
	                    return result;
	                }

	                Boolean size = result.matchSize(objWords[2]);
	                if (size != null) {
	                    result.changeBig(size);
	                    result.actiondir = result.defDir();
	                    result.onDirectionChanged(result.actiondir);
	                    return result;
	                }

	                ActionParseException cause =
	                    new ActionParseException(
	                        Messages.UNKNOWN_ACTION.formatted(objWords[2])
	                    );

	                throw new ObjectParseException(
	                    Messages.UNKNOWN_DIRECTION.formatted("\"" + objectText + "\""),
	                    cause
	                );
	            }

	            if (objWords.length == 4) {
	                Integer dir = result.matchDirection(objWords[2]);
	                if (dir == null) {
	                    ActionParseException cause =
	                        new ActionParseException(
	                            Messages.UNKNOWN_ACTION.formatted(objWords[2])
	                        );
	                    throw new ObjectParseException(
	                        Messages.INVALID_DIRECTION.formatted("\"" + objectText + "\""),
	                        cause
	                    );
	                }

	                result.actiondir = dir;
	                result.onDirectionChanged(result.actiondir);

	                Boolean size = result.matchSize(objWords[3]);
	                if (size == null) {
	                    throw new ObjectParseException(
	                        Messages.INVALID_MARIO_SIZE.formatted("\"" + objectText + "\"")
	                    );
	                }

	                result.changeBig(size);
	                return result;
	            }
	        }

	        throw new ObjectParseException(
	            Messages.INVALID_GAME_OBJECT + "\"" + objectText + "\""
	        );
	    }

	    return null;
	}


	
	@Override
	public void die() {
		game.marioDies();
		super.die();
	}
	
	
	
	public void updateFirst() {

	    // 1) GRAVEDAD SIEMPRE
	    this.falling = false;

	    Position below = this.pos.add(1, 0);  // una casilla debajo

	    if (this.pos.getRow() == game.DIM_Y - 1) {
	        this.die();
	        return;
	    }

	    // si NO hay tierra debajo -> cae una casilla y termina el turno
	    if (!Land.getIcon2().equals(game.positionToString(below.getCol(), below.getRow()))) {
	        this.falling = true;
	        this.pos = below;
	        game.doInteraction(this);
	        return;
	    }

	    // 2) MOVIMIENTO AUTOMÁTICO HORIZONTAL SOLO SI NO ESTÁ PARADO
	    if (!stopped) {

	        Position movido = this.pos.add(0, this.actiondir);

	        boolean canMove =
	            game.dentroDeTablero(movido) &&
	            movido.getCol() >= 0 && movido.getCol() < game.DIM_X &&
	            !Land.getIcon2().equals(game.positionToString(movido.getCol(), movido.getRow()));

	        if (!canMove) {
	            this.semistopped = true;
	        } else {
	            this.pos = movido;
	        }

	        if (this.semistopped) {
	            this.actiondir *= -1;
	            onDirectionChanged(this.actiondir);
	            this.semistopped = false;
	        }

	        game.doInteraction(this);
	    }
	}


	
	
	

	
	protected Boolean matchSize(String name) {
		if(getSizeShortCutB().equalsIgnoreCase(name) || 
			   getSizeNameB().equalsIgnoreCase(name))
			return true;
		else if( getSizeShortCutS().equalsIgnoreCase(name) || 
			   getSizeNameS().equalsIgnoreCase(name))
			return false;
		return null;
	}
	
	
	// Comprueba si Mario puede poner los PIES en newFeet.
	// Si big==true, tambi n verifica la celda de arriba (cabeza).
	private boolean canOccupy(Position newFeet) {
	    // pies dentro y no hay Land
	    if (!game.dentroDeTablero(newFeet)) return false;
	    if (Land.getIcon2().equals(game.positionToString(newFeet.getCol(), newFeet.getRow())))
	        return false;

	    if (this.big) {
	        Position head = new Position(newFeet.getRow() - 1, newFeet.getCol());
	        if (!game.dentroDeTablero(head)) return false;
	        if (Land.getIcon2().equals(game.positionToString(head.getCol(), head.getRow())))
	            return false;
	    }
	    return true;
	}
	

	
	@Override
	public boolean move(Action a) {
	    stompedThisAction = 0;

		final int startRow = this.pos.getRow();
		final int startCol = this.pos.getCol();
		
		int oldDirCol = this.dirCol;
		
	    switch (a) {
	        case LEFT: {
	        	this.stopped = false;
	        	this.falling = false;
        		this.dirCol = -1; // icono mirando a la izda (si aplicas)
	            Position next = this.pos.add(0, a.getX()); // X = -1
	            if (canOccupy(next)) {
	                this.pos = next;
	            }
	            else
	            	dirCol = 1;
		            
	        	
	        	game.doInteraction(this);
	            break;
	        }

	        case RIGHT: {
	        	this.stopped = false;
	        	this.falling = false;
        		this.dirCol = 1;
	            Position next = this.pos.add(0, a.getX()); // X = +1
	            if (canOccupy(next)) {
	                this.pos = next;
	            }
	            else {
	            	dirCol = -1;
	            	//this.stopped = false; 
	            }
	            game.doInteraction(this);
	            break;
	        }

	        case UP: {
	            this.falling = false;

	            Position up = this.pos.add(a.getY(), 0); // a.getY() debería ser -1
	            if (canOccupy(up)) {
	                this.pos = up;
	            }

	            game.doInteraction(this);
	            break;
	        }



	        case DOWN: {
	        	this.stopped = false;
                this.falling = true;
        		Position down = this.pos.add(a.getY(), 0); // Y = +1
	            if (canOccupy(down)) {
	                while (true) {
	                    Position fall = this.pos.add(1, 0);
	                    if(!canOccupy(fall)) {
	                    	break;
	                    }
	                    this.pos = fall;
	                    game.doInteraction(this);
	                    if(this.pos.getRow()==game.DIM_Y-1) {
	                    	//game.marioDies();
	                    	this.die();
	                    	break;
                    	}
	                    
	                }
		        } 
	            else {
	                this.dirCol = 0;
	                this.stopped = true; 
	                this.falling = false; 	                
	                
	                break;
	            }
	            game.doInteraction(this);
	            break;
	        }

	        case STOP: {
	            this.dirCol = 0;
	            this.stopped = true;
	            this.falling = false;   
	            game.doInteraction(this);
	            break;
	        }

	        default:
	            break;
	            
		   }

		if(oldDirCol == -1 && this.dirCol != -1)
			this.actiondir = 1;
		
		this.movedByActions = (this.pos.getRow() != startRow) || (this.pos.getCol() != startCol) || this.stopped;

	    return this.movedByActions;
	    
	}

	
	
	
	
	//SETTERS Y GETTERS
	public boolean wasDamagedAt(Position p) {
	    return lastDamagePos != null && lastDamagePos.equals(p);
	}

	public void markDamageAt(Position p) {
	    this.lastDamagePos = p;
	}
	@Override
	public void addAction(Action act) {
		actions.add(act);
	}
	
    protected void onDirectionChanged(int newDir) {
        this.dirCol = newDir; 
    }
    
	public boolean getStopped() {
		return this.stopped;
	}
	
	public boolean getSemiStopped() {
		return this.semistopped;
	}
	
	
	public boolean getFalling() {
		return this.falling;
	}
	
	
	@Override
	public String getIcon() {
		if(this.dirCol == 1) return Messages.MARIO_RIGHT;
		else if (this.dirCol == -1) return Messages.MARIO_LEFT;
		else return Messages.MARIO_STOP;
	}
	
	public int defDir() { 
		return 1;
	}
	
	protected String defSize() {
		return "BIG";
	}
	
	public boolean getBig() {
		return this.big;
	}
	
	public int getDir() {
		return this.actiondir;
	}
	
	public void changeBig(boolean value) {
		this.big = value;
	}
	
	public String getShortcut() {
		return "M".toLowerCase();
	}
	
	public String getName() {
		return "MARIO";
	}
	
	public String getSizeShortCutB() {
		return "B";
	}
	
	public String getSizeNameB(){
		return "BIG";
	}
	
	public String getSizeShortCutS() {
		return "S";
	}
	
	public String getSizeNameS(){
		return "SMALL";
	}
	
	public void setPos(Position pos) {
		this.pos = pos; 
	}
	
	
	
	//NO HACEN NADA
	@Override
	public void update() {}
	

	@Override
	public Boolean matchAbierto(String name) {return null;}

	@Override
	protected void vaciar(boolean b) {}	 
	

}