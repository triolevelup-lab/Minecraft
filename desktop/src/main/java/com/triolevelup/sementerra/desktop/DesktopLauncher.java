package com.triolevelup.sementerra.desktop;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.triolevelup.sementerra.Jogo;
import com.triolevelup.sementerra.Plataforma;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;

/** Abre o jogo no Windows, Linux ou Mac. */
public class DesktopLauncher {
    /** Cada sistema tem o seu lugar para guardar dados; -Dsementerra.pasta=... escolhe outro. */
    static File pasta() {
        String p = System.getProperty("sementerra.pasta"); if (p != null) return new File(p); String so = System.getProperty("os.name", "").toLowerCase(), casa = System.getProperty("user.home", ".");
        if (so.contains("win")) { String a = System.getenv("APPDATA"); return new File(a != null ? a : casa, "Sementerra"); } if (so.contains("mac")) return new File(casa, "Library/Application Support/Sementerra"); String x = System.getenv("XDG_DATA_HOME"); return new File(x != null && !x.isEmpty() ? x : casa + "/.local/share", "sementerra");
    }
    static final class Pc implements Plataforma {
        private final File f = DesktopLauncher.pasta(); Pc() { if (!f.isDirectory() && !f.mkdirs()) System.err.println("Sem acesso a " + f); }
        @Override public File pasta() { return f; } @Override public boolean celular() { return false; } @Override public void ouvirRede(boolean v) {} @Override public void teclado(boolean v) {} @Override public void vibrar(int ms) {}
        private ControlePc ctl; @Override public String controle(float[] e, boolean[] b) { if (ctl == null) ctl = new ControlePc(); return ctl.ler(e, b); }
        @Override public String aparelho() { return System.getProperty("user.name", ""); }
    }
    static Lwjgl3ApplicationConfiguration config() {
        Lwjgl3ApplicationConfiguration c = new Lwjgl3ApplicationConfiguration(); c.setTitle("Sementerra"); c.setWindowedMode(1280, 720); c.setMaximized(true); c.setWindowSizeLimits(480, 300, -1, -1); c.setBackBufferConfig(8, 8, 8, 8, 24, 0, 0); c.useVsync(true); c.setForegroundFPS(0); c.setIdleFPS(30); c.setAudioConfig(8, 1024, 5);
        if (DesktopLauncher.class.getResource("/icone/icone128.png") != null) c.setWindowIcon(Files.FileType.Classpath, "icone/icone128.png", "icone/icone64.png", "icone/icone32.png", "icone/icone16.png"); if (System.getProperty("os.name", "").toLowerCase().contains("mac")) c.useGlfwAsync(); return c;
    }
    public static void main(String[] args) {
        Pc p = new Pc(); final Jogo j = new Jogo(p); Runtime.getRuntime().addShutdownHook(new Thread("guardar ao desligar") { @Override public void run() { j.salvarJa(8000); } }); try { new Lwjgl3Application(j, config()); } catch (Throwable e) {
            e.printStackTrace(); try { PrintStream s = new PrintStream(new FileOutputStream(new File(p.pasta(), "erro.txt"))); e.printStackTrace(s); s.close(); } catch (Exception q) { System.err.println(q); }
            try { javax.swing.JOptionPane.showMessageDialog(null, "O Sementerra não conseguiu abrir.\n\n" + e + "\n\nDetalhes em " + new File(p.pasta(), "erro.txt") + "\nAtualize o driver de vídeo e tente de novo.", "Sementerra", javax.swing.JOptionPane.ERROR_MESSAGE); } catch (Throwable q) { System.err.println(q); } System.exit(1);
        }
        System.exit(0);
    }
}
