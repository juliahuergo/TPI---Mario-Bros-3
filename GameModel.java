package tp1.logic;

import tp1.exceptions.OffBoardException;
import tp1.exceptions.GameLoadException;
import tp1.exceptions.GameModelException;
import tp1.exceptions.ObjectParseException;

public interface GameModel {
	public boolean isFinished();
	public int numLives();
	public void reduceTime(boolean reseteado);
	public void reset(Integer level);
	public void exit();
	public boolean move(Action a);
	public void update(boolean movido);
	public boolean justReset();
	public void setReset(boolean reset);
	public void addObject(String[] objWords) throws OffBoardException, ObjectParseException;
	public boolean dentroDeTablero(Position movido);
	public void save(String fileName) throws GameModelException;
	public void load(String fileName) throws GameLoadException;
}
