/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reproductormusica;

import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 *
 * @author Mario
 */
public class Reproductor {

    private Clip clip;
    private Cancion cancionActual;

    public void reproducir(Cancion cancion) {
        if (clip != null) {
            clip.close();
            clip = null;
        }
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(new File(cancion.getArchivo()));
            clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
            cancionActual = cancion;
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(null, "No se pudo reproducir la cancion.");
        }
    }

    public void pausar() {
        if (clip != null) {
            clip.stop();
        }
    }

    public void reanudar() {
        if (clip != null) {
            clip.start();
        }
    }

    public void detener() {
        if (clip != null) {
            clip.stop();
            clip.setFramePosition(0);
        }
    }

    public boolean estaReproduciendo() {
        return clip != null && clip.isRunning();
    }

    public Cancion getCancionActual() {
        return cancionActual;
    }

    public double getDuracion() {
        if (clip != null) {
            return clip.getMicrosecondLength() / 1000000.0;
        }
        return 0;
    }

    public double getPosicion() {
        if (clip != null) {
            return clip.getMicrosecondPosition() / 1000000.0;
        }
        return 0;
    }
}
