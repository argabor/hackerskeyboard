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

// Modified by the Argabor fork: allow only the legacy voice IME; remove the intent fallback.

package com.google.android.voiceime;


import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.inputmethodservice.InputMethodService;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;
import android.view.inputmethod.InputMethodSubtype;

/**
 * Triggers voice recognition through an enabled legacy voice IME.
 */
public class VoiceRecognitionTrigger {

    private static final String TAG = "VoiceRecognitionTrigger";
    private final InputMethodService mInputMethodService;

    private BroadcastReceiver mReceiver;

    private ImeTrigger mTrigger;

    public VoiceRecognitionTrigger(InputMethodService inputMethodService) {
        mInputMethodService = inputMethodService;
        mTrigger = getTrigger();
    }

    private ImeTrigger getTrigger() {
        try {
            return ImeTrigger.isInstalled(mInputMethodService)
                    ? new ImeTrigger(mInputMethodService) : null;
        } catch (RuntimeException e) {
            Log.w(TAG, "Legacy voice IME lookup failed");
            return null;
        }
    }

    public boolean isInstalled() {
        return mTrigger != null;
    }

    public boolean isEnabled() {
        return isNetworkAvailable();
    }

    /**
     * Starts a voice recognition. The language of the recognition will match
     * the voice search language settings, or the locale of the calling IME.
     */
    public void startVoiceRecognition() {
        startVoiceRecognition(null);
    }

    /**
     * Starts a voice recognition
     *
     * @param language The language in which the recognition should be done. If
     *            the recognition is done through the Google voice typing, the
     *            parameter is ignored and the recognition is done using the
     *            locale of the calling IME.
     * @see InputMethodSubtype
     */
    public void startVoiceRecognition(String language) {
        mTrigger = getTrigger();
        if (mTrigger != null) {
            try {
                mTrigger.startVoiceRecognition(language);
            } catch (RuntimeException e) {
                mTrigger = null;
                Log.w(TAG, "Legacy voice IME could not start");
            }
        }
    }

    public void onStartInputView() {
        // The legacy IME handles its own results. Only refresh its availability.
        mTrigger = getTrigger();
    }

    private boolean isNetworkAvailable() {
        try {
            ConnectivityManager connectivityManager = (ConnectivityManager) mInputMethodService
                    .getSystemService(
                    Context.CONNECTIVITY_SERVICE);
            final NetworkInfo info = connectivityManager.getActiveNetworkInfo();
            return info != null && info.isConnected();
        } catch (SecurityException e) {
            // The IME does not have the permission to check the networking
            // status. We hope for the best.
            return true;
        }
    }

    /**
     * Register a listener to receive a notification every time the status of
     * Voice IME may have changed. The {@link Listener} should
     * update the UI to reflect the current status of Voice IME. When
     * {@link Listener} is registered,
     * {@link #unregister(Context)} must be called when the IME is dismissed
     * {@link InputMethodService#onDestroy()}.
     */
    public void register(final Listener listener) {
        mReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                final String action = intent.getAction();
                if (action.equals(ConnectivityManager.CONNECTIVITY_ACTION)) {
                    listener.onVoiceImeEnabledStatusChange();
                }
            }
        };
        final IntentFilter filter = new IntentFilter();
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        mInputMethodService.registerReceiver(mReceiver, filter);
    }

    /**
     * Unregister the {@link Listener}.
     */
    public void unregister(Context context) {
        if (mReceiver != null) {
            mInputMethodService.unregisterReceiver(mReceiver);
            mReceiver = null;
        }
    }

    public interface Listener {

        /**
         * The enable status of Voice IME may have changed.
         */
        void onVoiceImeEnabledStatusChange();
    }
}
