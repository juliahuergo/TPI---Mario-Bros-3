package tp1.control.commands;

import java.util.Arrays;

import tp1.exceptions.CommandParseException;
import tp1.exceptions.CommandExecuteException;
import tp1.exceptions.GameModelException;

import tp1.logic.GameModel;
import tp1.view.GameView;
import tp1.view.Messages;

public class AddObjectCommand extends AbstractCommand {
	private static final String NAME = Messages.COMMAND_ADD_NAME;
    private static final String SHORTCUT = Messages.COMMAND_ADD_SHORTCUT;
    private static final String DETAILS = Messages.COMMAND_ADD_DETAILS; 
    private static final String HELP = Messages.COMMAND_ADD_HELP + Messages.LINE_SEPARATOR + Messages.TAB + Messages.TAB + Messages.COMMAND_AD_HELP_FORMAT + Messages.COMMAND_AD_HELP_EX;
    private String[] objectWords;

    
    public AddObjectCommand() {
		super(NAME, SHORTCUT, DETAILS, HELP);
	}
	

    @Override
    public Command parse(String[] commandWords) throws CommandParseException {

        if (!commandWords[0].equalsIgnoreCase(Messages.COMMAND_ADD_NAME) &&
            !commandWords[0].equalsIgnoreCase(Messages.COMMAND_ADD_SHORTCUT)) {
            return null; 
        }

        if (commandWords.length < 3) {
            throw new CommandParseException(Messages.COMMAND_INCORRECT_PARAMETER_NUMBER); 
        }
        
        AddObjectCommand resul = new AddObjectCommand();
        resul.objectWords = Arrays.copyOfRange(commandWords, 1, commandWords.length);

        //this.objectWords = Arrays.copyOfRange(commandWords, 1, commandWords.length);

        //return this;
        return resul;
    }
  
    
    
    @Override
    public void execute(GameModel game, GameView view) throws CommandExecuteException {
        try {
            game.addObject(objectWords);
            view.showGame();
        } 
        catch (GameModelException e) {
            throw new CommandExecuteException(Messages.ERROR_COMMAND_EXECUTE, e);
        }
    }



}
