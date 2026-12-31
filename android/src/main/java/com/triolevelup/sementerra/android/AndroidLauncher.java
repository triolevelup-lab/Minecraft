package com.triolevelup.sementerra.android;

import android.content.Context;
import android.graphics.Rect;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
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
        super.onCreate(estado); AndroidApplicationConfiguration c = new AndroidApplicationConfiguration(); c.useImmersiveMode = true; c.useAccelerometer = false; c.useCompass = false; c.useGyroscope = false; Video.escolher(c); c.useWakelock = true;
        recorte(); initialize(new Jogo(this), c); bordas();
    }
    /** O polegar que começa na borda está andando ou olhando em volta: do Android 10 em diante, o sistema entenderia o gesto de voltar e abriria a pausa. */
    private void bordas() {
        if (Build.VERSION.SDK_INT < 29) return; final View v = getWindow().getDecorView();
        v.addOnLayoutChangeListener(new View.OnLayoutChangeListener() { @Override public void onLayoutChange(View q, int e, int c, int d, int b, int e0, int c0, int d0, int b0) { try { View.class.getMethod("setSystemGestureExclusionRects", java.util.List.class).invoke(v, java.util.Collections.singletonList(new Rect(0, 0, d - e, b - c))); } catch (ReflectiveOperationException x) { android.util.Log.w("sementerra", "sem borda", x); } } });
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
