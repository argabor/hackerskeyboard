/*
 * Copyright (C) 2011 Google Inc.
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

// Modified by the Argabor fork: discover and switch only to an enabled voice subtype.

package com.google.android.voiceime;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

/**
 * Triggers a voice recognition using Google voice typing.
 */
class ImeTrigger implements Trigger {

    private static final String VOICE_IME_SUBTYPE_MODE = "voice";

    private static final String VOICE_IME_PACKAGE_PREFIX = "com.google.android";

    private final InputMethodService mInputMethodService;

    private static final class VoiceIme {
        final String id;
        final InputMethodSubtype subtype;

        VoiceIme(String id, InputMethodSubtype subtype) {
            this.id = id;
            this.subtype = subtype;
        }
    }

    public ImeTrigger(InputMethodService inputMethodService) {
        mInputMethodService = inputMethodService;
    }

    /**
     * Switches to Voice IME.
     */
    @Override
    public void startVoiceRecognition(String language) {
        InputMethodManager inputMethodManager = getInputMethodManager(mInputMethodService);

        VoiceIme voiceIme = findEnabledVoiceIme(inputMethodManager);
        if (voiceIme == null) {
            return;
        }

        inputMethodManager.setInputMethodAndSubtype(mInputMethodService.getWindow().getWindow()
                .getAttributes().token,
                voiceIme.id, voiceIme.subtype);
    }

    private static InputMethodManager getInputMethodManager(InputMethodService inputMethodService) {
        return (InputMethodManager) inputMethodService
                .getSystemService(Context.INPUT_METHOD_SERVICE);
    }

    private static VoiceIme findEnabledVoiceIme(InputMethodManager inputMethodManager) {
        if (inputMethodManager == null) {
            return null;
        }
        for (InputMethodInfo inputMethodInfo : inputMethodManager.getEnabledInputMethodList()) {
            if (!inputMethodInfo.getComponent().getPackageName()
                    .startsWith(VOICE_IME_PACKAGE_PREFIX)) {
                continue;
            }
            for (InputMethodSubtype subtype :
                    inputMethodManager.getEnabledInputMethodSubtypeList(inputMethodInfo, true)) {
                if (VOICE_IME_SUBTYPE_MODE.equals(subtype.getMode())) {
                    return new VoiceIme(inputMethodInfo.getId(), subtype);
                }
            }
        }
        return null;
    }

    /**
     * Returns true if a compatible voice IME and voice subtype are enabled.
     */
    public static boolean isInstalled(InputMethodService inputMethodService) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.ICE_CREAM_SANDWICH) {
            return false;
        }

        return findEnabledVoiceIme(getInputMethodManager(inputMethodService)) != null;
    }

    @Override
    public void onStartInputView() {
        // Empty. Voice IME pastes the recognition result directly into the text
        // view
    }
}
