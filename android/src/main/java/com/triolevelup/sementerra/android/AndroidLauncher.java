package com.triolevelup.sementerra.android;

import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.WindowManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.triolevelup.sementerra.Jogo;
import com.triolevelup.sementerra.Plataforma;
import java.io.File;

/** Abre o jogo no Android. */
public class AndroidLauncher extends AndroidApplication implements Plataforma {
    private WifiManager.MulticastLock trava;
    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado); AndroidApplicationConfiguration c = new AndroidApplicationConfiguration(); c.useImmersiveMode = true; c.useAccelerometer = false; c.useCompass = false; c.useGyroscope = false; c.depth = 24; c.r = c.g = c.b = 8; c.a = 0; c.useWakelock = true;
        recorte(); initialize(new Jogo(this), c);
    }
    /** Ocupa também a faixa da câmera (o campo só existe do Android 9 em diante, por isso a reflexão). */
    private void recorte() { if (Build.VERSION.SDK_INT >= 28) try { WindowManager.LayoutParams p = getWindow().getAttributes(); WindowManager.LayoutParams.class.getField("layoutInDisplayCutoutMode").setInt(p, 1); getWindow().setAttributes(p); } catch (ReflectiveOperationException e) { android.util.Log.w("sementerra", "sem recorte", e); } }
    @Override public File pasta() { File f = getExternalFilesDir(null); return f != null && (f.exists() || f.mkdirs()) ? f : getFilesDir(); }
    @Override public boolean celular() { return true; }
    /** Sem esta trava, muitos aparelhos descartam os avisos da rede para poupar bateria. */
    @Override public synchronized void ouvirRede(boolean v) { try { if (v && trava == null) { WifiManager w = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE); trava = w.createMulticastLock("sementerra"); trava.setReferenceCounted(true); } if (trava != null) if (v) trava.acquire(); else if (trava.isHeld()) trava.release(); } catch (RuntimeException e) { Gdx.app.error("rede", String.valueOf(e)); } }
    @Override public void teclado(boolean v) { Gdx.input.setOnscreenKeyboardVisible(v); }
    private final ControleDroide ctl = new ControleDroide();
    @Override public String controle(float[] e, boolean[] b) { return ctl.ler(e, b); }
    @Override public boolean dispatchKeyEvent(KeyEvent e) { return ctl.tecla(e) || super.dispatchKeyEvent(e); }
    @Override public boolean dispatchGenericMotionEvent(MotionEvent e) { return ctl.movimento(e) || super.dispatchGenericMotionEvent(e); }
    @Override public void vibrar(int ms) { try { if (!ctl.vibrar(ms)) Gdx.input.vibrate(ms); } catch (RuntimeException e) { Gdx.app.error("vibrar", String.valueOf(e)); } }
    @Override public String aparelho() { return Build.MODEL == null ? "" : Build.MODEL; }
    @Override protected void onDestroy() { ouvirRede(false); super.onDestroy(); }
}
