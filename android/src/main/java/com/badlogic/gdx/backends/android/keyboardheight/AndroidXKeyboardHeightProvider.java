package com.badlogic.gdx.backends.android.keyboardheight;

import android.app.Activity;

/**
 * Substitui a classe de mesmo nome do libGDX (que depende de androidx) pela implementacao
 * padrao baseada em PopupWindow. Assim o APK nao precisa carregar androidx + kotlin.
 */
public class AndroidXKeyboardHeightProvider extends StandardKeyboardHeightProvider {
    public AndroidXKeyboardHeightProvider(Activity activity) {
        super(activity);
    }
}
