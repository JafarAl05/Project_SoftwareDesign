package be.uantwerpen.sd.project.command;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

/** Unit test of CommandHistory. The commands are MOCKS: we only check what the history calls. */
class CommandHistoryUTest {
    private CommandHistory history;
    private Command a;
    private Command b;

    @BeforeEach
    void setUp() {
        history = new CommandHistory();
        a = mock(Command.class);
        b = mock(Command.class);
    }

    @Test
    void runUndoRedo() {
        history.run(a);
        verify(a).execute();
        history.undo();
        verify(a).undo();
        history.redo();
        verify(a, times(2)).execute();
    }

    @Test
    void undoGoesBackwardsInOrder() {
        history.run(a);
        history.run(b);
        history.undo();
        verify(b).undo();
        verify(a, never()).undo();
        history.undo();
        verify(a).undo();
    }

    @Test
    void emptyHistoryDoesNothing() {
        history.undo();
        history.redo();
        verifyNoInteractions(a);
    }

    @Test
    void newCommandClearsRedo() {
        history.run(a);
        history.undo();
        history.run(b);
        history.redo();                       // nothing left to redo
        verify(a, times(1)).execute();
    }

    @Test
    void clearForgetsEverything() {
        history.run(a);
        history.clear();
        history.undo();
        verify(a, never()).undo();
    }
}
