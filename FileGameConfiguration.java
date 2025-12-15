package tp1.logic;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import tp1.exceptions.GameLoadException;
import tp1.exceptions.ObjectParseException;
import tp1.exceptions.OffBoardException;
import tp1.logic.gameobjects.GameConfiguration; 
import tp1.logic.gameobjects.GameObject;
import tp1.logic.gameobjects.GameObjectFactory;

public class FileGameConfiguration implements GameConfiguration {

	private int time;
	private int points;
	private int lives;
	private List<GameObject> gameObjects;
	

	public FileGameConfiguration(String fileName, GameWorld game) throws GameLoadException {
	    this.gameObjects = new ArrayList<>();

	    try (BufferedReader br = new BufferedReader(openConfigFile(fileName))) {

	        String line = br.readLine();
	        if (line == null) {
	            throw new GameLoadException("File is empty: " + fileName);
	        }

	        String[] statusParts = line.trim().split("\\s+");
	        if (statusParts.length != 3) {
	            throw new GameLoadException("Incorrect game status \"" + line + "\"");
	        }

	        try {
	            this.time   = Integer.parseInt(statusParts[0]);
	            this.points = Integer.parseInt(statusParts[1]);
	            this.lives  = Integer.parseInt(statusParts[2]);
	        }
	        catch(NumberFormatException nfe) {
	            throw new GameLoadException("Incorrect game status \"" + line + "\"", nfe);
	        }

	        while ((line = br.readLine()) != null) {
	            String[] objWords = line.trim().split("\\s+");
	            if (objWords.length == 0 || objWords[0].isEmpty()) continue;

	            GameObject obj = GameObjectFactory.parse(objWords);
	            obj.init(game);
	            this.gameObjects.add(obj);
	        }

	    } catch (FileNotFoundException e) {
	        throw new GameLoadException("File not found: \"" + fileName + "\"", e);
	    } catch (IOException e) {
	        throw new GameLoadException("Error reading file: " + fileName, e);
	    } catch (NumberFormatException e) {
	        throw new GameLoadException("Invalid number format in file", e);
	    } catch (ObjectParseException | OffBoardException e) {
	        throw new GameLoadException("Invalid file \"" + fileName + "\" configuration", e);
	    } 
	}

	
	private static FileReader openConfigFile(String fileName) throws FileNotFoundException {
	    try {
	        return new FileReader(fileName);
	    } catch (FileNotFoundException e) {
	        if (!fileName.endsWith(".txt")) {
	            String alt = fileName + ".txt";
	            try {
	                return new FileReader(alt);
	            } catch (FileNotFoundException e2) {
	            }
	        }
	    }

	    throw new FileNotFoundException(fileName+ " (El sistema no puede encontrar el archivo especificado)");
	}



	//GETTERS
	@Override
	public int getRemainingTime() {
		return this.time;
	}

	@Override
	public int points() {
		return this.points;
	}

	@Override
	public int numLives() {
		return this.lives;
	}

	@Override
	public List<GameObject> getObjects() {
		return this.gameObjects;
	}
}