package be.uantwerpen.sd.project.command;

/** COMMAND: this is our extra pattern */
public interface Command {
    void execute();

    void undo();
}
//We use command as an interface (every change to the mealplan is an object)
