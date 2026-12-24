package org.pocketworkstation.pckeyboard;

import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class EditorPrivacyTest {
    @Test
    public void allFourPasswordVariationsBlockAssistanceAndLearning() {
        int[] passwords = {
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD
                        | InputType.TYPE_NUMBER_FLAG_SIGNED | InputType.TYPE_NUMBER_FLAG_DECIMAL,
        };
        for (int type : passwords) {
            assertPassword(type, EditorInfo.IME_ACTION_DONE);
            assertPassword(type, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        }
    }

    @Test
    public void conflictingTextAndImeFlagsCannotOverridePassword() {
        int type = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                | InputType.TYPE_TEXT_FLAG_AUTO_COMPLETE | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE;
        assertPassword(type, EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
    }

    @Test
    public void equalVariationBitsDoNotMakeOtherInputClassesPasswords() {
        assertEquals(InputType.TYPE_DATETIME_VARIATION_DATE, InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        assertEquals(InputType.TYPE_TEXT_VARIATION_URI, InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        assertEquals(EditorPrivacy.NORMAL, EditorPrivacy.from(
                InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_DATE, 0));
        assertEquals(EditorPrivacy.NORMAL, EditorPrivacy.from(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI, 0));
        assertEquals(EditorPrivacy.NORMAL, EditorPrivacy.from(
                InputType.TYPE_CLASS_PHONE | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0));
        assertEquals(EditorPrivacy.NORMAL, EditorPrivacy.from(
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD, 0));
    }

    @Test
    public void noPersonalizedLearningIsSeparateFromPasswordAndInputFlags() {
        int type = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT;
        EditorPrivacy normal = EditorPrivacy.from(type, EditorInfo.IME_ACTION_DONE);
        assertTrue(normal.allowsLearning());
        assertTrue(normal.allowsEditorAssistance());

        EditorPrivacy noLearning = EditorPrivacy.from(type,
                EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING | EditorInfo.IME_ACTION_DONE);
        assertEquals(EditorPrivacy.NO_PERSONALIZED_LEARNING, noLearning);
        assertFalse(noLearning.allowsLearning());
        assertTrue(noLearning.allowsEditorAssistance());

        assertEquals(EditorPrivacy.NORMAL, EditorPrivacy.from(
                type | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING, 0));
        assertEquals(EditorPrivacy.NORMAL, EditorPrivacy.from(
                type | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, EditorInfo.IME_ACTION_DONE));
    }

    @Test
    public void disabledVoiceIsBlockedInEveryEditor() {
        for (EditorPrivacy privacy : EditorPrivacy.values()) {
            assertFalse(privacy.name(), privacy.allowsVoice(false));
        }
    }

    @Test
    public void enabledVoiceRequiresAnActiveNonPasswordEditor() {
        assertTrue(EditorPrivacy.NORMAL.allowsVoice(true));
        assertTrue(EditorPrivacy.NO_PERSONALIZED_LEARNING.allowsVoice(true));
        assertFalse(EditorPrivacy.NO_EDITOR.allowsVoice(true));
        assertFalse(EditorPrivacy.PASSWORD.allowsVoice(true));
    }

    private static void assertPassword(int type, int imeOptions) {
        EditorPrivacy privacy = EditorPrivacy.from(type, imeOptions);
        assertEquals(EditorPrivacy.PASSWORD, privacy);
        assertFalse(privacy.allowsVoice(true));
        assertFalse(privacy.allowsEditorAssistance());
        assertFalse(privacy.allowsLearning());
    }
}
