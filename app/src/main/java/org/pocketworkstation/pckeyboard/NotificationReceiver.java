// Modified by the Argabor Hacker's Keyboard fork for Android 16.

package org.pocketworkstation.pckeyboard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.inputmethod.InputMethodManager;

public class NotificationReceiver extends BroadcastReceiver {
    static final String ACTION_SHOW = "io.github.argabor.hackerskeyboard.SHOW";

    private final LatinIME mIME;

    NotificationReceiver(LatinIME ime) {
        mIME = ime;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!ACTION_SHOW.equals(intent.getAction())) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            mIME.requestShowSelf(0);
        } else if (mIME.mToken != null) {
            InputMethodManager imm = (InputMethodManager)
                context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInputFromInputMethod(mIME.mToken, 0);
            }
        }
    }
}
