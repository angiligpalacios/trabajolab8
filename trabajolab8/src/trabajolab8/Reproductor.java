/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package trabajolab8;
/**
 *
 * @author ANGILI PALACIOS
 */
import java.io.File;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.swing.SwingUtilities;

public class Reproductor {
    public static final int STOP = 0;
    public static final int PLAY = 1;
    public static final int PAUSE = 2;

    private Clip audio;
    private Cancion cancion;
    private int estado = STOP;
    private Runnable alMover = new Runnable() {
        public void run() {
        }
    };
    private Runnable alFin = new Runnable() {
        public void run() {
        }
    };
    private Runnable alFallo = new Runnable() {
        public void run() {
        }
    };

    public static AudioInputStream abrir(File archivo) throws Exception {
        AudioInputStream in = AudioSystem.getAudioInputStream(archivo);
        AudioFormat base = in.getFormat();
        if (AudioFormat.Encoding.PCM_SIGNED.equals(base.getEncoding())) {
            return in;
        }
        AudioFormat pcm = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                base.getSampleRate(),
                16,
                base.getChannels(),
                base.getChannels() * 2,
                base.getSampleRate(),
                false);
        return AudioSystem.getAudioInputStream(pcm, in);
    }

    public void play(Cancion c) {
        if (c == null) {
            return;
        }
        try {
            if (audio != null && cancion == c) {
                if (estado == PLAY) {
                    return;
                }
                audio.start();
                estado = PLAY;
                return;
            }
            cerrarAudio();
            AudioInputStream entrada = abrir(new File(c.getArchivo()));
            audio = AudioSystem.getClip();
            audio.open(entrada);
            entrada.close();
            cancion = c;
            if (c.getDuracion() <= 0) {
                c.setDuracion(audio.getMicrosecondLength() / 1000000.0);
            }
            final Clip este = audio;
            este.addLineListener(new javax.sound.sampled.LineListener() {
                public void update(LineEvent e) {
                    if (e.getType() != LineEvent.Type.STOP) {
                        return;
                    }
                    if (estado != PLAY) {
                        return;
                    }
                    long fin = este.getMicrosecondLength();
                    if (fin > 0 && este.getMicrosecondPosition() >= fin - 50000) {
                        SwingUtilities.invokeLater(new Runnable() {
                            public void run() {
                                stop();
                                alFin.run();
                            }
                        });
                    }
                }
            });
            audio.start();
            estado = PLAY;
        } catch (Exception ex) {
            cerrarAudio();
            cancion = null;
            alFallo.run();
        }
    }

    public void pause() {
        if (audio != null && estado == PLAY) {
            estado = PAUSE;
            audio.stop();
        }
    }

    public void stop() {
        estado = STOP;
        if (audio != null) {
            audio.stop();
            audio.setMicrosecondPosition(0);
        }
    }

    public void cerrar() {
        cerrarAudio();
        cancion = null;
    }

    private void cerrarAudio() {
        estado = STOP;
        if (audio != null) {
            audio.stop();
            audio.close();
            audio = null;
        }
    }

    public int getEstado() {
        return estado;
    }

    public Cancion getCancion() {
        return cancion;
    }

    public double getPosicion() {
        if (audio == null) {
            return 0;
        }
        return audio.getMicrosecondPosition() / 1000000.0;
    }

    public void setAlMover(Runnable r) {
        alMover = r;
    }

    public void setAlFin(Runnable r) {
        alFin = r;
    }

    public void setAlFallo(Runnable r) {
        alFallo = r;
    }
}