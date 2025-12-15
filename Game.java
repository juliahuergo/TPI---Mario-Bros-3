package tp1.logic;

import tp1.view.ConsoleView;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;


import java.util.ArrayList;
import java.util.List;
import tp1.exceptions.OffBoardException;
import tp1.exceptions.GameLoadException;
import tp1.exceptions.GameModelException;
import tp1.exceptions.ObjectParseException;
import tp1.logic.gameobjects.*;
import tp1.view.Messages;

public class Game implements GameStatus, GameWorld, GameModel {

	public static final int DIM_X = 30;
	public static final int DIM_Y = 15;
	
	private String tablero[][];
	
	private int remainingTime;
	private int points;
	private int lives;
	private int nLevel = 0;
	
	private boolean victory;
	private boolean finished;
	private boolean justReset;
	
	private GameObjectContainer gameObjects;
	
	private ConsoleView view;
	private GameConfiguration fileLoader;
	

	public Game(int nLevel) {
		this.nLevel = nLevel;
		this.remainingTime = 100;
		this.points = 0; 
		this.lives = 3;
		this.gameObjects = new GameObjectContainer(); 
		if(nLevel == 0)
			initLevel0();
		else if(nLevel == -1)
			initLevel_1();
		else if(nLevel == 2)
			initLevel2();
		else 
			initLevel1();
		this.tablero = new String[DIM_Y][DIM_X];
		this.victory = false;
		this.view = new ConsoleView(this);
		this.finished = false;
		this.justReset = false;
		this.fileLoader = null; 
	}
	
	
	//SETTERS Y GETTERS
	public void setTime(int time) {
		this.remainingTime = time;
	}
	
	
	public void minusLives() {
		this.lives--;
	}
	
	public boolean playerWins() {
		return this.victory;
	}
	
	public boolean justReset() {
		return this.justReset;
	}
	
	public void setReset(boolean reset) {
		this.justReset = reset;
	}
	
	public boolean playerLoses() {
		return (numLives() <= 0);
	}
	
	

	public int remainingTime() {
		return this.remainingTime;
	}
	
	public void reduceTime(boolean reseteado) {
		if(!reseteado)
			this.remainingTime--;
	}

	public int points() {
		return this.points;
	}

	public int numLives() {
		return this.lives;
	}
	
	
	
	public String positionToString(int col, int row) {
		
		Position aux = new Position(row, col);
		return gameObjects.postitionToString(aux);
	}


	
	public void addPoints(int n) {
		this.points += n;
	}
	
	//Nuevo m todo
	public boolean isFinished() {
		return this.finished || this.victory || this.playerLoses() || this.remainingTime <= 0;
	}
	
	//Nuevo m todo
	// Not mandatory but recommended
	public void exit() {
		this.finished = true;
	}
	
	
	public boolean dentroDeTablero(Position pos) {
		return pos.getCol() >= 0 && pos.getCol() < DIM_X && pos.getRow() >= 0 && pos.getRow() < DIM_Y;
	}
	
	public void addAction(Action act, GameItem other) {
		if(act != null) {
			other.addAction(act);
		}	
	}

	
	public void marioExited() {
		this.points += ((this.remainingTime - 1) * 10);
		this.remainingTime = 1;
		this.victory = true;
	}
	
	public void marioDies() {
		this.lives--;
		if(this.lives > 0) {
			this.justReset = true;
			this.reset(null);
		}
		else {
			gameObjects.clean();
			exit();
		}
	}

	@Override
	public String toString() {
	    StringBuilder sb = new StringBuilder();

	    sb.append(remainingTime)
	      .append(" ")
	      .append(points)
	      .append(" ")
	      .append(lives)
	      .append(System.lineSeparator());

	    sb.append(gameObjects.toString());

	    return sb.toString();
	}



	
	// Resetea en su propio nivel o según configuración cargada
	public void reset(Integer level) {
	    int keepPoints = this.points;
	    int keepLives  = this.lives;

	    if (level == null) {
	        if (this.nLevel == -1 && this.fileLoader != null) {
	            applyConfiguration(this.fileLoader);
	            this.justReset = true;
	            this.points = keepPoints;
	            this.lives = keepLives;
	            return;
	        }
	        level = this.nLevel;
	    }

	    this.nLevel = level;

	    if (this.nLevel == 0) {
	        initLevel0();
	        this.points = keepPoints;
	        this.lives  = keepLives;
	        this.nLevel = 0;
	    }
	    else if (this.nLevel == 1) {
	        initLevel1();
	        this.points = keepPoints;
	        this.lives  = keepLives;
	        this.nLevel = 1;
	    }
	    else if (this.nLevel == -1) {
	        initLevel_1();
	        this.nLevel = -1;
	    }
	    else {
	        initLevel2();
	        this.points = keepPoints;
	        this.lives  = keepLives;
	        this.nLevel = 2;
	    }
	}

	
	
	public void update(boolean movido) {
		if(this.remainingTime > 0) {
	        if (justReset) return;
			this.gameObjects.update(movido);
		}
	}

	
	
	public void doInteraction(GameItem other) {
		gameObjects.doInteraction(other);
		gameObjects.clean();
	}
	
	
	public void addObject(String[] objWords) throws OffBoardException, ObjectParseException {

	    String objectText = String.join(" ", objWords);

	    //creo el objeto
	    GameObject obj = GameObjectFactory.parse(objWords);


	    // Compruebo posicion
	    Position pos = obj.getPos(); // o como lo tengas

	    if (!dentroDeTablero(pos)) {
	        throw new OffBoardException(Messages.OBJECT_POSITION_OFF_BOARD + "\"" + objectText + "\"");
	    }
	    
	    //si todo esta bien llamo a add de gameObjectContainer
	    obj.init(this);
	    this.gameObjects.add(obj);
	}

	
	public void addMushroom(Position pos) {
		gameObjects.add(new Mushroom(this, pos));
	}
	
	public void killGoombas(Position pos) {
		gameObjects.killGoombas(pos);
	}
	
	public boolean move(Action a) {
	    return gameObjects.move(a);
	}
	
	private void initLevel0() {
		this.nLevel = 0;
		this.remainingTime = 100;
		
		this.gameObjects = new GameObjectContainer();
		
		// 1. Mapa
		for(int col = 0; col < 15; col++) {
			gameObjects.add(new Land(this, new Position(13,col)));
			gameObjects.add(new Land(this, new Position(14,col)));		
		}

		gameObjects.add(new Land(this, new Position(Game.DIM_Y-3,9)));
		gameObjects.add(new Land(this, new Position(Game.DIM_Y-3,12)));
		for(int col = 17; col < Game.DIM_X; col++) {
			gameObjects.add(new Land(this, new Position(Game.DIM_Y-2, col)));
			gameObjects.add(new Land(this, new Position(Game.DIM_Y-1, col)));		
		}

		gameObjects.add(new Land(this, new Position(9,2)));
		gameObjects.add(new Land(this, new Position(9,5)));
		gameObjects.add(new Land(this, new Position(9,6)));
		gameObjects.add(new Land(this, new Position(9,7)));
		gameObjects.add(new Land(this, new Position(5,6)));
		
		// Salto final
		int tamX = 8, tamY= 8;
		int posIniX = Game.DIM_X-3-tamX, posIniY = Game.DIM_Y-3;
		
		for(int col = 0; col < tamX; col++) {
			for (int fila = 0; fila < col+1; fila++) {
				gameObjects.add(new Land(this, new Position(posIniY- fila, posIniX+ col)));
			}
		}
		
		gameObjects.add(new ExitDoor(this, new Position(Game.DIM_Y-3, Game.DIM_X-1)));

		gameObjects.add(new Mario(this, new Position(Game.DIM_Y-3, 0)));
		
		gameObjects.add(new Goomba(this, new Position(0, 19)));
	}
	
	
	private void initLevel1() {
		this.nLevel = 1;
		this.remainingTime = 100;
		
		this.gameObjects = new GameObjectContainer();
		
		// 1. Mapa
		for(int col = 0; col < 15; col++) {
			gameObjects.add(new Land(this, new Position(13,col)));
			gameObjects.add(new Land(this, new Position(14,col)));		
		}

		gameObjects.add(new Land(this, new Position(Game.DIM_Y-3,9)));
		gameObjects.add(new Land(this, new Position(Game.DIM_Y-3,12)));
		for(int col = 17; col < Game.DIM_X; col++) {
			gameObjects.add(new Land(this, new Position(Game.DIM_Y-2, col)));
			gameObjects.add(new Land(this, new Position(Game.DIM_Y-1, col)));		
		}

		gameObjects.add(new Land(this, new Position(9,2)));
		gameObjects.add(new Land(this, new Position(9,5)));
		gameObjects.add(new Land(this, new Position(9,6)));
		gameObjects.add(new Land(this, new Position(9,7)));
		gameObjects.add(new Land(this, new Position(5,6)));
		
		// Salto final
		int tamX = 8, tamY= 8;
		int posIniX = Game.DIM_X-3-tamX, posIniY = Game.DIM_Y-3;
		
		for(int col = 0; col < tamX; col++) {
			for (int fila = 0; fila < col+1; fila++) {
				gameObjects.add(new Land(this, new Position(posIniY- fila, posIniX+ col)));
			}
		}
		
		gameObjects.add(new ExitDoor(this, new Position(Game.DIM_Y-3, Game.DIM_X-1)));

		// 3. Personajes
		gameObjects.add(new Mario(this, new Position(Game.DIM_Y-3, 0)));

		
		gameObjects.add(new Goomba(this, new Position(0, 19)));
		gameObjects.add(new Goomba(this, new Position(4, 6)));
		gameObjects.add(new Goomba(this, new Position(12, 6)));
		gameObjects.add(new Goomba(this, new Position(12, 8)));
		gameObjects.add(new Goomba(this, new Position(10, 10)));
		gameObjects.add(new Goomba(this, new Position(12, 11)));
		gameObjects.add(new Goomba(this, new Position(12, 14)));
		
	}
	
	private void initLevel2() {
		this.nLevel = 2;
		this.remainingTime = 100;
		
		this.gameObjects = new GameObjectContainer();
		
		// 1. Mapa
		for(int col = 0; col < 15; col++) {
			gameObjects.add(new Land(this, new Position(13,col)));
			gameObjects.add(new Land(this, new Position(14,col)));		
		}

		gameObjects.add(new Land(this, new Position(Game.DIM_Y-3,9)));
		gameObjects.add(new Land(this, new Position(Game.DIM_Y-3,12)));
		for(int col = 17; col < Game.DIM_X; col++) {
			gameObjects.add(new Land(this, new Position(Game.DIM_Y-2, col)));
			gameObjects.add(new Land(this, new Position(Game.DIM_Y-1, col)));		
		}

		gameObjects.add(new Land(this, new Position(9,2)));
		gameObjects.add(new Land(this, new Position(9,5)));
		gameObjects.add(new Land(this, new Position(9,6)));
		gameObjects.add(new Land(this, new Position(9,7)));
		gameObjects.add(new Land(this, new Position(5,6)));
		
		// Salto final
		int tamX = 8, tamY= 8;
		int posIniX = Game.DIM_X-3-tamX, posIniY = Game.DIM_Y-3;
		
		for(int col = 0; col < tamX; col++) {
			for (int fila = 0; fila < col+1; fila++) {
				gameObjects.add(new Land(this, new Position(posIniY- fila, posIniX+ col)));
			}
		}
		
		gameObjects.add(new ExitDoor(this, new Position(Game.DIM_Y-3, Game.DIM_X-1)));

		// 3. Personajes
		gameObjects.add(new Mario(this, new Position(Game.DIM_Y-3, 0)));

		
		gameObjects.add(new Goomba(this, new Position(0, 19)));
		gameObjects.add(new Goomba(this, new Position(4, 6)));
		gameObjects.add(new Goomba(this, new Position(12, 6)));
		gameObjects.add(new Goomba(this, new Position(12, 8)));
		gameObjects.add(new Goomba(this, new Position(10, 10)));
		gameObjects.add(new Goomba(this, new Position(12, 11)));
		gameObjects.add(new Goomba(this, new Position(12, 14)));
		
		
		gameObjects.add(new Box(this, new Position(9,4)));
		
		
		gameObjects.add(new Mushroom(this, new Position(12,8)));
		gameObjects.add(new Mushroom(this, new Position(2,20)));
		
	}

	private void initLevel_1() {
		this.lives = 3;
		this.points = 0;
	    this.nLevel = -1;
	    this.remainingTime = 100;

	    this.gameObjects = new GameObjectContainer();
	}
	
	//Ficheros
	
	public void save(String fileName) throws GameModelException {
	    try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
	        pw.print(this.toString());
	    }
	    catch (IOException e) {
	        throw new GameModelException("Error writing file: " + fileName, e); //AÑADÍ LA CAUSA PARA QUE NO SE PIERDA
	    }
	}
	
	private void applyConfiguration(GameConfiguration config) {
	    this.gameObjects = new GameObjectContainer();

	    for (GameObject template : config.getObjects()) {
	        try {
	            String line = template.toString().trim();
	            String[] objWords = line.split("\\s+");

	            GameObject clone = GameObjectFactory.parse(objWords);
	            clone.init(this);              
	            this.gameObjects.add(clone);
	        }
	        catch (ObjectParseException | OffBoardException e) {
	            throw new RuntimeException("Internal error rebuilding configuration", e);
	        }
	    }

	    this.remainingTime = config.getRemainingTime();
	    this.points        = config.points();
	    this.lives         = config.numLives();

	    this.victory  = false;
	    this.finished = false;
	    this.justReset = false;
	}



	public void load(String fileName) throws GameLoadException {
		try {
		    GameConfiguration config = new FileGameConfiguration(fileName, this);
	
		    this.fileLoader = config;
	
		    this.nLevel = -1; 
	
		    applyConfiguration(config);
		}
	    catch (GameLoadException e) {
	        // Re-lanza sin modificar → mantiene toda la cadena de causas
	        throw e;
	    }
	    catch (Exception e) {
	        // Cualquier error inesperado también debe ser GameLoadException
	        throw new GameLoadException("Invalid file \"" + fileName + "\" configuration", e);
	    }
	}	
}
