package tp1.logic;

import tp1.exceptions.PositionParseException;
import tp1.view.Messages;

public class Position {

	private int col;
	private int row;

	public Position(int row, int col) {
		this.col = col;
		this.row = row;
	}
	

	public Position add(int toRow, int toCol) {
		return new Position(this.row + toRow, this.col + toCol);
	}
	
    public static Position parse(String s) throws PositionParseException {
        s = s.trim();

        try {
            // (row,col)
            if (!s.startsWith("(") || !s.endsWith(")")) {
                throw new PositionParseException("Invalid position format: " + s);
            }

            
            String cords = s.substring(1, s.length() - 1);

            // quitamos coma
            String[] parts = cords.split(",");
            if (parts.length != 2) {
                throw new PositionParseException("Invalid position format: " + s);
            }

            int row = Integer.parseInt(parts[0].trim());
            int col = Integer.parseInt(parts[1].trim());

            return new Position(row, col);
        }
        catch (NumberFormatException e) {
            throw new PositionParseException(Messages.INVALID_POSITION.formatted("\"" + s + "\""), e);
        }
    }
    
    //GETTERS
	public int getRow() {return this.row;}
	public int getCol() {return this.col;}
}