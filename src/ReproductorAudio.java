import javazoom.jl.player.*;
import java.io.*;
import javax.swing.*;

public class ReproductorAudio {

    private static Player reproductor;
    private static Thread hilo;

    public static void detener() {
        if (reproductor != null) {
            reproductor.close();
            reproductor = null;
        }
        if (hilo != null) {
            hilo.interrupt();
            hilo = null;
        }
    }

    public static void reproducir(java.net.URL url) {
        detener();

        hilo = new Thread(() -> {
            try {
                InputStream is = url.openStream();
                BufferedInputStream bis = new BufferedInputStream(is);
                reproductor = new Player(bis);
                reproductor.play();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(new JFrame(), e);
            }
        });

        hilo.start();
    }
}