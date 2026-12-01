package controlador;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.util.HashMap;
import java.util.Map;

/**
 * Reproduce los 4 sonidos del juego usando {@link Clip}.
 * Los archivos viven en {@code resources/sonidos}. Cada uno se carga una vez.
 */
public class ControladorSonido {

    /**
     * Sonido de la pantalla de bienvenida.
     */

    public static final String INICIO = "inicio";
    /**
     * Música durante la partida (se repite en bucle).
     */

    public static final String JUEGO = "juego";
    /**
     * Efecto cuando un murciélago te toca.
     */
    public static final String COLISION = "colision";

    /**
     * Sonido al perder.
     */
    public static final String GAME_OVER = "gameover";

    /**
     * Atributo clips (uso interno de la clase).
     */
    private final Map<String, Clip> clips = new HashMap<>();

    /**
     * Carga los cuatro sonidos. Si alguno falla, el juego sigue sin ese sonido.
     */
    public ControladorSonido() {
        cargar(INICIO);
        cargar(JUEGO);
        cargar(COLISION);
        cargar(GAME_OVER);
    }

    private void cargar(String nombre) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(vista.Recursos.ubicar("sonidos/" + nombre + ".wav"));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clips.put(nombre, clip);
        } catch (Exception e) {
            System.err.println("No se pudo cargar el sonido " + nombre + ": " + e.getMessage());
        }
    }

    /**
     * Reproduce un sonido una vez desde el principio.
     *
     * @param nombre uno de los nombres constantes de esta clase
     */
    public void reproducir(String nombre) {
        Clip clip = clips.get(nombre);
        if (clip != null) {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        }
    }

    /**
     * Reproduce un sonido en bucle hasta que se llame a {@link #detener(String)}.
     *
     * @param nombre uno de los nombres constantes de esta clase
     */
    public void reproducirEnBucle(String nombre) {
        Clip clip = clips.get(nombre);
        if (clip != null) {
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /**
     * Detiene un sonido.
     *
     * @param nombre uno de los nombres constantes de esta clase
     */
    public void detener(String nombre) {
        Clip clip = clips.get(nombre);
        if (clip != null) {
            clip.stop();
        }
    }
}