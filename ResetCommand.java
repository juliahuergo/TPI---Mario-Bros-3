package tp1.control.commands;

import tp1.exceptions.CommandParseException;
import tp1.logic.GameModel;
import tp1.view.GameView;
import tp1.view.Messages;


public class ResetCommand extends AbstractCommand {
    
    private static final String NAME = Messages.COMMAND_RESET_NAME;
    private static final String SHORTCUT = Messages.COMMAND_RESET_SHORTCUT;
    private static final String DETAILS = Messages.COMMAND_RESET_DETAILS;
    private static final String HELP = Messages.COMMAND_RESET_HELP;
    private Integer nLevel = null; // null = reset mismo nivel

    public ResetCommand() {
        super(NAME, SHORTCUT, DETAILS, HELP);
    }

    public ResetCommand(int level) {
        super(NAME, SHORTCUT, DETAILS, HELP);
        this.nLevel = level;
    }

    
    @Override
    public Command parse(String[] commandWords) throws CommandParseException {
        if (!matchCommandName(commandWords[0])) return null;

        if (commandWords.length == 2) { // reset con parámetro
            try {
                int level = Integer.parseInt(commandWords[1]);
                if(level >=-1 && level <= 2)
                	return new ResetCommand(level);
                else //Nuevo:
                	throw new CommandParseException(Messages.INVALID_LEVEL_NUMBER);
            } //Nuevo;
            catch (NumberFormatException nfe) {
            	throw new CommandParseException(Messages.LEVEL_NOT_A_NUMBER_ERROR.formatted(commandWords[1]), nfe);
            }
        } 
        
        else if(commandWords.length > 2) {
        	throw new CommandParseException(Messages.COMMAND_INCORRECT_PARAMETER_NUMBER);
        }
        
        else { // reset sin parámetros → mismo nivel
            return new ResetCommand();
        }
    }

    @Override
    public void execute(GameModel game, GameView view) {

        // reset sin parámetro -> reinicia MISMO nivel
        if (this.nLevel == null) {
            game.reset(null);
            game.setReset(false);
            view.showGame();
            return;
        }

        // reset con parámetro -> salto a nivel concreto
        if (this.nLevel >= -1 && this.nLevel <= 2) {
            game.reset(this.nLevel);
            game.setReset(false);
            view.showGame();
        } 
        else {
            view.showError(Messages.INVALID_LEVEL_NUMBER);
        }
    }
}
