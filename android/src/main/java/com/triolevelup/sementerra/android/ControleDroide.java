package com.triolevelup.sementerra.android;

import android.os.Vibrator;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import com.triolevelup.sementerra.ui.Controle;

/** Junta os eventos de um controle ligado ao celular (USB ou Bluetooth) no formato que o jogo lê a cada quadro. */
public final class ControleDroide {
    private final float[] eixo = new float[6]; private final boolean[] b = new boolean[Controle.N], pulso = new boolean[Controle.N]; private final boolean[] cruz = new boolean[4]; private float l2, r2; private String nome; private int id = -1; private long confere;

    private static boolean controle(int fonte) { return (fonte & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD || (fonte & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK; }
    private static InputDevice aparelho(int id) { try { return id > 0 ? InputDevice.getDevice(id) : null; } catch (RuntimeException e) { return null; } }
    private void veio(InputDevice d, int de) { id = de; if (nome == null) nome = d == null || d.getName() == null ? "controle" : d.getName(); }
    /** Alavancas, gatilhos e cruz direcional. */
    public synchronized boolean movimento(MotionEvent e) {
        if ((e.getSource() & InputDevice.SOURCE_JOYSTICK) != InputDevice.SOURCE_JOYSTICK || e.getActionMasked() != MotionEvent.ACTION_MOVE) return false; InputDevice d = aparelho(e.getDeviceId()); veio(d, e.getDeviceId()); boolean antigo = d != null && d.getMotionRange(MotionEvent.AXIS_RX) != null && d.getMotionRange(MotionEvent.AXIS_LTRIGGER) == null && d.getMotionRange(MotionEvent.AXIS_BRAKE) == null;
        eixo[0] = e.getAxisValue(MotionEvent.AXIS_X); eixo[1] = e.getAxisValue(MotionEvent.AXIS_Y); eixo[2] = e.getAxisValue(antigo ? MotionEvent.AXIS_RX : MotionEvent.AXIS_Z); eixo[3] = e.getAxisValue(antigo ? MotionEvent.AXIS_RY : MotionEvent.AXIS_RZ);
        eixo[4] = Math.max(e.getAxisValue(MotionEvent.AXIS_LTRIGGER), e.getAxisValue(MotionEvent.AXIS_BRAKE)); eixo[5] = Math.max(e.getAxisValue(MotionEvent.AXIS_RTRIGGER), e.getAxisValue(MotionEvent.AXIS_GAS)); float x = e.getAxisValue(MotionEvent.AXIS_HAT_X), y = e.getAxisValue(MotionEvent.AXIS_HAT_Y); cruz(0, y < -0.5f); cruz(1, x > 0.5f); cruz(2, y > 0.5f); cruz(3, x < -0.5f); return true;
    }
    private void cruz(int i, boolean v) { if (v && !cruz[i]) pulso[Controle.CIMA + i] = true; cruz[i] = v; }
    private static int qual(int k) {
        switch (k) {
            case KeyEvent.KEYCODE_BUTTON_A: case KeyEvent.KEYCODE_DPAD_CENTER: return Controle.A; case KeyEvent.KEYCODE_BUTTON_B: return Controle.B; case KeyEvent.KEYCODE_BUTTON_X: return Controle.X; case KeyEvent.KEYCODE_BUTTON_Y: return Controle.Y;
            case KeyEvent.KEYCODE_BUTTON_L1: return Controle.LB; case KeyEvent.KEYCODE_BUTTON_R1: return Controle.RB; case KeyEvent.KEYCODE_BUTTON_L2: return Controle.LT; case KeyEvent.KEYCODE_BUTTON_R2: return Controle.RT; case KeyEvent.KEYCODE_BUTTON_SELECT: case KeyEvent.KEYCODE_BACK: return Controle.VOLTA; case KeyEvent.KEYCODE_BUTTON_START: case KeyEvent.KEYCODE_MENU: return Controle.INICIO;
            case KeyEvent.KEYCODE_BUTTON_THUMBL: return Controle.L3; case KeyEvent.KEYCODE_BUTTON_THUMBR: return Controle.R3; case KeyEvent.KEYCODE_DPAD_UP: return Controle.CIMA; case KeyEvent.KEYCODE_DPAD_RIGHT: return Controle.DIR; case KeyEvent.KEYCODE_DPAD_DOWN: return Controle.BAIXO; case KeyEvent.KEYCODE_DPAD_LEFT: return Controle.ESQ; default: return -1;
        }
    }
    /** Botões; as setas de um teclado comum continuam sendo teclado. */
    public synchronized boolean tecla(KeyEvent e) {
        int i = qual(e.getKeyCode()); if (i < 0 || !controle(e.getSource()) && !KeyEvent.isGamepadButton(e.getKeyCode())) return false; if (e.getAction() != KeyEvent.ACTION_DOWN && e.getAction() != KeyEvent.ACTION_UP) return true; veio(id == e.getDeviceId() ? null : aparelho(e.getDeviceId()), e.getDeviceId()); boolean v = e.getAction() == KeyEvent.ACTION_DOWN; if (i == Controle.LT) l2 = v ? 1 : 0; else if (i == Controle.RT) r2 = v ? 1 : 0; if (v && !b[i]) pulso[i] = true; b[i] = v; return true;
    }
    /** Estado para um quadro do jogo; um aperto rápido entre dois quadros não se perde. */
    public synchronized String ler(float[] x, boolean[] q) {
        if (nome == null) return null; long t = System.currentTimeMillis(); if (t > confere) { confere = t + 1500; if (sumiu()) { limpar(); return null; } } System.arraycopy(eixo, 0, x, 0, 6); x[4] = Math.max(x[4], Math.max(l2, pulso[Controle.LT] ? 1 : 0)); x[5] = Math.max(x[5], Math.max(r2, pulso[Controle.RT] ? 1 : 0)); for (int i = 0; i < 14; i++) { q[i] = b[i] || pulso[i] || i >= Controle.CIMA && cruz[i - Controle.CIMA]; } java.util.Arrays.fill(pulso, false); return nome;
    }
    /** Desligou ou saiu do alcance? (sem resposta do sistema, considera que continua aqui) */
    private boolean sumiu() { try { return id > 0 && InputDevice.getDevice(id) == null; } catch (RuntimeException e) { return false; } }
    private void limpar() { nome = null; id = -1; l2 = r2 = 0; java.util.Arrays.fill(eixo, 0); java.util.Arrays.fill(b, false); java.util.Arrays.fill(cruz, false); }
    /** Treme o próprio controle, se ele tiver motor. */
    public synchronized boolean vibrar(int ms) { InputDevice d = aparelho(id); if (d == null) return false; Vibrator v = d.getVibrator(); if (!v.hasVibrator()) return false; v.vibrate(ms); return true; }
}
