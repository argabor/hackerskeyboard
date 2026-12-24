/*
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

package org.pocketworkstation.pckeyboard;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Insets;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowMetrics;

/**
 * Keeps the keyboard clear of the navigation bar on Android 15 and later, where
 * the input method window is drawn edge to edge. Earlier versions already place
 * the input view above the bar, so nothing changes there.
 */
final class ImeInsets {
    private static final int EDGE_TO_EDGE_SDK = 35;

    private ImeInsets() {
    }

    /**
     * Pads the bottom of the input view by the height of the navigation bar.
     * The keys keep their size and position, and the view's background fills
     * the area behind the bar.
     */
    static void keepAboveNavigationBar(View inputView) {
        if (Build.VERSION.SDK_INT >= EDGE_TO_EDGE_SDK) {
            installBottomInset(inputView);
        }
    }

    @TargetApi(EDGE_TO_EDGE_SDK)
    private static void installBottomInset(View inputView) {
        // Always add to the original padding: insets arrive repeatedly.
        final int basePaddingBottom = inputView.getPaddingBottom();
        inputView.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                // Only insets not already handled by a parent are reported here.
                int bottom = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout()).bottom;
                view.setPadding(view.getPaddingLeft(), view.getPaddingTop(),
                        view.getPaddingRight(), basePaddingBottom + bottom);
                return insets;
            }
        });
        // The view is added to an existing window, possibly more than once.
        inputView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                view.requestApplyInsets();
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
            }
        });
    }

    /**
     * Returns a copy of the metrics narrowed by navigation bars at the sides, as
     * in landscape with button navigation, or null if no change is needed. The
     * system already keeps the input method window itself between those bars.
     */
    static DisplayMetrics withoutSideNavigationBars(Context context, DisplayMetrics metrics) {
        if (Build.VERSION.SDK_INT < EDGE_TO_EDGE_SDK) return null;
        return narrowMetrics(context, metrics);
    }

    @TargetApi(EDGE_TO_EDGE_SDK)
    private static DisplayMetrics narrowMetrics(Context context, DisplayMetrics metrics) {
        WindowManager windowManager =
                (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        WindowMetrics window = windowManager.getCurrentWindowMetrics();
        Insets bars = window.getWindowInsets().getInsetsIgnoringVisibility(
                WindowInsets.Type.navigationBars());
        int available = window.getBounds().width() - bars.left - bars.right;
        if (bars.left + bars.right == 0 || available <= 0
                || available >= metrics.widthPixels) {
            return null;
        }
        DisplayMetrics narrowed = new DisplayMetrics();
        narrowed.setTo(metrics);
        narrowed.widthPixels = available;
        return narrowed;
    }
}