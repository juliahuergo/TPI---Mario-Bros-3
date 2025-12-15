package tp1.logic.gameobjects;

import tp1.logic.Position;
import tp1.logic.Action;

public interface GameItem {
	
	public Boolean matchAbierto(String name);
	
	public  boolean isAlive();
	
	public  boolean isInPosition(Position pos);

	public  boolean interactWith(GameItem item);
	
	public void addAction(Action act);
	
	public boolean move(Action act);

	public default boolean receiveInteraction(Land obj) {
		return false;
	}
	public default boolean receiveInteraction(ExitDoor obj) {
		return false;
	}
	public default boolean receiveInteraction(Mario obj) {
		return false;
	}
	public default boolean receiveInteraction(Goomba obj) {
		return false;
	}
	
	public default boolean receiveInteraction(Mushroom obj) {
		return false;
	}
	
	public default boolean receiveInteraction(Box obj) {
		return false;
	}
	
	public default boolean isSolid() {
		return false;
	}	
}