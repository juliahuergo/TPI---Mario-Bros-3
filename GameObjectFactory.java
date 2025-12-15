package tp1.logic.gameobjects;


import java.util.Arrays;
import java.util.List;

import tp1.view.Messages;
import tp1.exceptions.ObjectParseException;
import tp1.exceptions.OffBoardException;
import tp1.logic.Game;



public class GameObjectFactory {
	
	private static final List<GameObject> availableObjects = Arrays.asList(
			new Land(),
			new ExitDoor(),
			new Goomba(),
			new Mario(),
			new Mushroom(),
			new Box()
		);
	
	public static GameObject parse(String[] objWords) throws ObjectParseException, OffBoardException {
		String objectText = String.join(" ", objWords);

		for (GameObject obj : availableObjects) {
	        GameObject parsed = obj.parse(objWords);   
	        if (parsed != null) {
	        	if (parsed.getCol() < 0 || parsed.getCol() >= Game.DIM_X || 
						parsed.getRow() < 0 || parsed.getRow() >= Game.DIM_Y) {
						throw new OffBoardException(Messages.OBJECT_POSITION_OFF_BOARD + "\"" + objectText + "\"");
					}
	        	
	            return parsed;
	        }
	    }
		
		throw new ObjectParseException(Messages.UNKNOWN_GAME_OBJECT + "\"" + objectText + "\"");

	}


	
}
