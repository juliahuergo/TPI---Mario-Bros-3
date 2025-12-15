package tp1.logic;

import java.util.ArrayList;
import java.util.List;

import tp1.logic.gameobjects.GameItem;
import tp1.logic.gameobjects.GameObject;
import tp1.view.Messages;

public class GameObjectContainer {
	private List<GameObject> gameObjects;

	public GameObjectContainer() {
		gameObjects = new ArrayList<GameObject>();
	}
	
	public void add(GameObject object) {
		this.gameObjects.add(object);
	}
	
	public String postitionToString(Position pos) {
		StringBuilder resul = new StringBuilder();
		for(GameObject g: gameObjects) {
			if(g.isInPosition(pos) && !g.isDead())
				resul.append(g.getIcon());
		}
		
		String resul2 = resul.toString();
		if(resul2.length() == 0)
			return Messages.EMPTY;
		return resul2;
	}
	
	public void update(boolean movido) {

	    List<GameObject> snapshot = new ArrayList<>(gameObjects);
	    
	    //Movemos a Mario
	    if(!movido) {
	    	for (GameObject obj : snapshot) {
	    		if (obj.isAlive()) {
	    			obj.updateFirst();   

	    		}
	    	}
	    }
	    
	    //Movemos al resto
	    snapshot = new ArrayList<>(gameObjects);   
	    
	    for (GameObject obj : snapshot) {
	        if (obj.isAlive()) {
	            obj.update();
	            doInteraction(obj);
	        }
	    }
	    clean();
	}


	
	public void doInteraction(GameItem other) {
		if(!other.isAlive()) return;

		/*for(GameObject obj: gameObjects) {
			if(obj.isAlive() && obj != other) {
				if(obj.interactWith(other)) {
					other.interactWith(obj);
				}
			}
		}*/
	    // Copia "fotografía" de la lista para poder modificar la original dentro de las interacciones.
	    List<GameObject> snapshot = new ArrayList<>(gameObjects);

	    for (GameObject obj : snapshot) { 
	        if (obj.isAlive() && obj != other) {
	            if (obj.interactWith(other)) {
	                other.interactWith(obj);
	            }
	        }
	    }
	}
	
	public boolean move(Action a) {
	    List<GameObject> snapshot = new ArrayList<>(gameObjects);
	    boolean movido = false;

	    for (GameObject obj : snapshot) {
	        movido = obj.move(a) || movido;
	    }

	    return movido;
	}
	
	public void killGoombas(Position pos) {
		for(GameObject g: gameObjects) {
			if(g.isInPosition(pos)) {
				g.setDead();
			}
		}
	}
	
	public void clean() {
		gameObjects.removeIf(o -> !o.isAlive());
	}
	
	@Override
	public String toString() {
	    StringBuilder sb = new StringBuilder();

	    for (GameObject obj : gameObjects) {  
	        sb.append(obj.toString())
	          .append(System.lineSeparator());
	    }

	    return sb.toString();
	}

}


