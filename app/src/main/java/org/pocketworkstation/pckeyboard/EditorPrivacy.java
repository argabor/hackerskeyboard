package org.pocketworkstation.pckeyboard;

import android.text.InputType;
import android.view.inputmethod.EditorInfo;

/** Privacy policy for the active editor, derived only from its advertised flags. */
enum EditorPrivacy {
    NO_EDITOR,
    NORMAL,
    NO_PERSONALIZED_LEARNING,
    PASSWORD;

    static EditorPrivacy from(int inputType, int imeOptions) {
        int inputClass = inputType & InputType.TYPE_MASK_CLASS;
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        if ((inputClass == InputType.TYPE_CLASS_TEXT
                && (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                        || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))
                || (inputClass == InputType.TYPE_CLASS_NUMBER
                        && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)) {
            return PASSWORD;
        }
        return (imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0
                ? NO_PERSONALIZED_LEARNING : NORMAL;
    }

    boolean allowsEditorAssistance() {
        return this == NORMAL || this == NO_PERSONALIZED_LEARNING;
    }

    boolean allowsVoice(boolean voiceEnabled) {
        return voiceEnabled && allowsEditorAssistance();
    }

    boolean allowsLearning() {
        return this == NORMAL;
    }
}
