package tp1.control.commands;

import tp1.exceptions.ActionParseException;
import tp1.exceptions.CommandParseException;
import tp1.logic.Action;
import tp1.logic.gameobjects.GameItem;
import tp1.logic.ActionList;
import tp1.logic.GameModel;
import tp1.view.GameView;
import tp1.view.Messages;

public class ActionCommand extends AbstractCommand {
	private static final String NAME = Messages.COMMAND_ACTION_NAME;
    private static final String SHORTCUT = Messages.COMMAND_ACTION_SHORTCUT;
    private static final String DETAILS = Messages.COMMAND_ACTION_DETAILS;
    private static final String HELP = Messages.COMMAND_ACTION_HELP;
    private ActionList actions;

    public ActionCommand() {
		super(NAME, SHORTCUT, DETAILS, HELP);
		actions = new ActionList();
	}
    
    
    public void addAction(Action a) {
    	this.actions.add(a);
    }
    
    @Override
    public Command parse(String[] commandWords) throws CommandParseException {
        if (!matchCommandName(commandWords[0])) return null;

        if (commandWords.length >= 2) {
            ActionCommand resul = new ActionCommand();
            boolean anyValid = false;
            ActionParseException firstInvalid = null;

            for (int i = 1; i < commandWords.length; i++) {
                try {
                    Action a = Action.parseAction(commandWords[i]);
                    resul.addAction(a);
                    anyValid = true;
                }
                catch (ActionParseException e) {
                    if (firstInvalid == null) {
                        firstInvalid = e;
                    }
                }
            }

            if (!anyValid) {
                throw new CommandParseException(Messages.INCORRECT_ACTION_COMMAND);
            }

            if (firstInvalid != null) {
                throw new CommandParseException(firstInvalid.getMessage());
            }

            //actions.clear();
            return resul;
        }
        else {
            throw new CommandParseException(Messages.COMMAND_INCORRECT_PARAMETER_NUMBER);
        }
    }

    
    @Override
	public void execute(GameModel game, GameView view) {
    	boolean movido = false;
	    game.setReset(false);

	    for (Action a : actions) {
    	    if (game.justReset()) {
    	    	break;
            }
    	    movido = game.move(a) || movido;
	    }
    	game.update(movido);
    	game.reduceTime(game.justReset());
	    view.showGame();
	}

}