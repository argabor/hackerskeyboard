package org.pocketworkstation.pckeyboard;

import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TextEntryStateTest {
    @After
    public void tearDown() {
        TextEntryState.endSession();
    }

    @Test
    public void passwordEntryCannotInheritOrCreateCorrectionState() {
        TextEntryState.newSession(EditorPrivacy.NORMAL);
        TextEntryState.acceptedDefault("example");
        TextEntryState.backspace();
        assertEquals(TextEntryState.State.UNDO_COMMIT, TextEntryState.getState());

        TextEntryState.newSession(EditorPrivacy.PASSWORD);
        TextEntryState.typedCharacter('1', false);
        TextEntryState.acceptedDefault("example");
        TextEntryState.selectedForCorrection();
        TextEntryState.backspace();
        assertEquals(TextEntryState.State.UNKNOWN, TextEntryState.getState());

        TextEntryState.newSession(EditorPrivacy.NORMAL);
        assertEquals(TextEntryState.State.START, TextEntryState.getState());
        TextEntryState.typedCharacter('e', false);
        assertEquals(TextEntryState.State.IN_WORD, TextEntryState.getState());
    }

    @Test
    public void noLearningEditorCanUndoItsOwnCorrectionButCannotInheritPriorState() {
        TextEntryState.newSession(EditorPrivacy.NORMAL);
        TextEntryState.selectedForCorrection();
        assertEquals(TextEntryState.State.CORRECTING, TextEntryState.getState());

        TextEntryState.newSession(EditorPrivacy.NO_PERSONALIZED_LEARNING);
        assertEquals(TextEntryState.State.START, TextEntryState.getState());
        TextEntryState.acceptedDefault("example");
        TextEntryState.backspace();
        assertEquals(TextEntryState.State.UNDO_COMMIT, TextEntryState.getState());

        TextEntryState.endSession();
        TextEntryState.acceptedSuggestion();
        assertEquals(TextEntryState.State.UNKNOWN, TextEntryState.getState());
        TextEntryState.newSession(EditorPrivacy.NORMAL);
        assertEquals(TextEntryState.State.START, TextEntryState.getState());
    }
}
