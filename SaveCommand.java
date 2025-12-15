package tp1.control.commands;

import tp1.exceptions.CommandExecuteException;
import tp1.exceptions.CommandParseException;
import tp1.exceptions.GameModelException;
import tp1.logic.GameModel;
import tp1.view.GameView;
import tp1.view.Messages;

public class SaveCommand extends AbstractCommand {

    private static final String NAME = Messages.COMMAND_SAVE_NAME;
    private static final String SHORTCUT = Messages.COMMAND_SAVE_SHORTCUT;
    private static final String DETAILS = Messages.COMMAND_SAVE_DETAILS; 
    private static final String HELP = Messages.COMMAND_SAVE_HELP;
    private String fileName;

    public SaveCommand() {
    	super(NAME, SHORTCUT, DETAILS, HELP);
    }

    @Override
    public Command parse(String[] commandWords) throws CommandParseException {

        if (!commandWords[0].equalsIgnoreCase(Messages.COMMAND_SAVE_NAME) &&
            !commandWords[0].equalsIgnoreCase(Messages.COMMAND_SAVE_SHORTCUT)) {
            return null;
        }

        if (commandWords.length != 2) {
            throw new CommandParseException(Messages.COMMAND_INCORRECT_PARAMETER_NUMBER);
        }
        
        SaveCommand resul = new SaveCommand();
        resul.fileName = commandWords[1];
        return resul;
        //this.fileName = commandWords[1];
        //return this;
    }

    @Override
    public void execute(GameModel game, GameView view) throws CommandExecuteException {
        try {
            game.save(fileName);
            view.showMessage(Messages.TAB+Messages.SAVED_CORRECT.formatted(fileName)+"\n");
        }
        catch (GameModelException e) {
            throw new CommandExecuteException(Messages.ERROR_COMMAND_EXECUTE, e);
        }
    }
}
