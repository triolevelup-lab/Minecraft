package com.triolevelup.sementerra.android;

import android.os.Bundle;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.triolevelup.sementerra.Jogo;

public class AndroidLauncher extends AndroidApplication {
    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        AndroidApplicationConfiguration c = new AndroidApplicationConfiguration();
        c.useImmersiveMode = true;
        c.useAccelerometer = false;
        c.useCompass = false;
        initialize(new Jogo(), c);
    }
}
