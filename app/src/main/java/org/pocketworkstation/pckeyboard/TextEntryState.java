/*
 * Copyright (C) 2008 The Android Open Source Project
 * 
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 * 
 * http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

// Modified by the Argabor Hacker's Keyboard fork for Android 16.

package org.pocketworkstation.pckeyboard;

public class TextEntryState {
    public enum State {
        UNKNOWN,
        START,
        IN_WORD,
        ACCEPTED_DEFAULT,
        PICKED_SUGGESTION,
        PUNCTUATION_AFTER_WORD,
        PUNCTUATION_AFTER_ACCEPTED,
        SPACE_AFTER_ACCEPTED,
        SPACE_AFTER_PICKED,
        UNDO_COMMIT,
        CORRECTING,
        PICKED_CORRECTION;
    }

    private static State sState = State.UNKNOWN;
    private static boolean sTracksInput;

    static void newSession(EditorPrivacy privacy) {
        sTracksInput = privacy.allowsEditorAssistance();
        reset();
    }
    
    public static void endSession() {
        sTracksInput = false;
        reset();
    }
    
    public static void acceptedDefault(CharSequence typedWord) {
        if (sTracksInput && typedWord != null) {
            sState = State.ACCEPTED_DEFAULT;
        }
    }

    // State.ACCEPTED_DEFAULT will be changed to other sub-states
    // (see "case ACCEPTED_DEFAULT" in typedCharacter() below),
    // and should be restored back to State.ACCEPTED_DEFAULT after processing for each sub-state.
    public static void backToAcceptedDefault(CharSequence typedWord) {
        if (!sTracksInput || typedWord == null) return;
        switch (sState) {
            case SPACE_AFTER_ACCEPTED:
            case PUNCTUATION_AFTER_ACCEPTED:
            case IN_WORD:
                sState = State.ACCEPTED_DEFAULT;
                break;
        }
    }

    public static void manualTyped() {
        reset();
    }

    public static void acceptedTyped() {
        if (sTracksInput) {
            sState = State.PICKED_SUGGESTION;
        }
    }

    public static void acceptedSuggestion() {
        if (sTracksInput) {
            sState = isCorrecting() ? State.PICKED_CORRECTION : State.PICKED_SUGGESTION;
        }
    }

    public static void selectedForCorrection() {
        if (sTracksInput) {
            sState = State.CORRECTING;
        }
    }

    public static void typedCharacter(char c, boolean isSeparator) {
        if (!sTracksInput) return;
        boolean isSpace = c == ' ';
        switch (sState) {
            case IN_WORD:
                if (isSpace || isSeparator) {
                    sState = State.START;
                } else {
                    // State hasn't changed.
                }
                break;
            case ACCEPTED_DEFAULT:
            case SPACE_AFTER_PICKED:
                if (isSpace) {
                    sState = State.SPACE_AFTER_ACCEPTED;
                } else if (isSeparator) {
                    sState = State.PUNCTUATION_AFTER_ACCEPTED;
                } else {
                    sState = State.IN_WORD;
                }
                break;
            case PICKED_SUGGESTION:
            case PICKED_CORRECTION:
                if (isSpace) {
                    sState = State.SPACE_AFTER_PICKED;
                } else if (isSeparator) {
                    // Swap 
                    sState = State.PUNCTUATION_AFTER_ACCEPTED;
                } else {
                    sState = State.IN_WORD;
                }
                break;
            case START:
            case UNKNOWN:
            case SPACE_AFTER_ACCEPTED:
            case PUNCTUATION_AFTER_ACCEPTED:
            case PUNCTUATION_AFTER_WORD:
                if (!isSpace && !isSeparator) {
                    sState = State.IN_WORD;
                } else {
                    sState = State.START;
                }
                break;
            case UNDO_COMMIT:
                if (isSpace || isSeparator) {
                    sState = State.ACCEPTED_DEFAULT;
                } else {
                    sState = State.IN_WORD;
                }
                break;
            case CORRECTING:
                sState = State.START;
                break;
        }
    }
    
    public static void backspace() {
        if (!sTracksInput) return;
        if (sState == State.ACCEPTED_DEFAULT) {
            sState = State.UNDO_COMMIT;
        } else if (sState == State.UNDO_COMMIT) {
            sState = State.IN_WORD;
        }
    }

    public static void reset() {
        sState = sTracksInput ? State.START : State.UNKNOWN;
    }

    public static State getState() {
        return sState;
    }

    public static boolean isCorrecting() {
        return sState == State.CORRECTING || sState == State.PICKED_CORRECTION;
    }
}

