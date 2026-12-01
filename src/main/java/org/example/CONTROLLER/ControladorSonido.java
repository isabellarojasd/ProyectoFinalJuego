package org.example.CONTROLLER;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.BufferedInputStream;
import java.io.InputStream;

/**
 * Controlador encargado de administrar los sonidos del videojuego.
 * Permite reproducir música de fondo y efectos de sonido.
 */
public class ControladorSonido {

    private Clip sonidoInicio;
    private Clip musicaJuego;
    private Clip sonidoColision;
    private Clip sonidoGameOver;
    private Clip sonidoRocio;
    private Clip sonidoFlor;
    private Clip sonidoMurcielagoMuerto;

    /**
     * Construye el controlador y carga los archivos de sonido.
     */
    public ControladorSonido() {
        sonidoInicio = cargarSonido("/Sonidos/inicio.wav");
        musicaJuego = cargarSonido("/Sonidos/juego.wav");
        sonidoColision = cargarSonido("/Sonidos/colision.wav");
        sonidoGameOver = cargarSonido("/Sonidos/gameover.wav");
        sonidoRocio = cargarSonido("/Sonidos/rocio.wav");
        sonidoFlor = cargarSonido("/Sonidos/flor.wav");
        sonidoMurcielagoMuerto = cargarSonido("/Sonidos/murcielago_muerto.wav");
    }

    /**
     * Carga un archivo de sonido desde los recursos del proyecto.
     *
     * @param ruta ruta del archivo de sonido
     * @return Clip cargado o null si ocurre un error
     */
    private Clip cargarSonido(String ruta) {
        try {
            InputStream recurso = getClass().getResourceAsStream(ruta);

            if (recurso == null) {
                System.err.println("No se encontró el sonido: " + ruta);
                return null;
            }

            try (InputStream entrada = new BufferedInputStream(recurso);
                 AudioInputStream audio = AudioSystem.getAudioInputStream(entrada)) {

                Clip clip = AudioSystem.getClip();
                clip.open(audio);
                return clip;
            }

        } catch (Exception e) {
            System.err.println("Error al cargar el sonido " + ruta
                    + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Reproduce el sonido de inicio.
     */
    public synchronized void reproducirInicio() {
        reproducirUnaVez(sonidoInicio);
    }

    /**
     * Reproduce continuamente la música del juego.
     */
    public synchronized void reproducirMusica() {
        if (musicaJuego != null) {
            musicaJuego.stop();
            musicaJuego.setFramePosition(0);
            musicaJuego.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /**
     * Reproduce el efecto de sonido de una colisión.
     */
    public synchronized void reproducirColision() {
        reproducirUnaVez(sonidoColision);
    }

    /**
     * Reproduce el sonido al recoger una gota de rocío.
     */
    public synchronized void reproducirRocio() {
        reproducirUnaVez(sonidoRocio);
    }

    /**
     * Reproduce el sonido al recoger una flor solar.
     */
    public synchronized void reproducirFlor() {
        reproducirUnaVez(sonidoFlor);
    }

    /**
     * Reproduce el sonido de la muerte de un murciélago.
     */
    public synchronized void reproducirMurcielagoMuerto() {
        reproducirUnaVez(sonidoMurcielagoMuerto);
    }

    /**
     * Reproduce el sonido de Game Over.
     */
    public synchronized void reproducirGameOver() {
        detenerMusica();
        reproducirUnaVez(sonidoGameOver);
    }

    /**
     * Reproduce un sonido una sola vez.
     *
     * @param clip sonido que se desea reproducir
     */
    private void reproducirUnaVez(Clip clip) {
        if (clip != null) {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        }
    }

    /**
     * Detiene la música de fondo.
     */
    public synchronized void detenerMusica() {
        if (musicaJuego != null && musicaJuego.isRunning()) {
            musicaJuego.stop();
        }
    }

    /**
     * Detiene todos los sonidos cargados.
     */
    public synchronized void detenerTodos() {
        detenerClip(sonidoInicio);
        detenerClip(musicaJuego);
        detenerClip(sonidoColision);
        detenerClip(sonidoGameOver);
        detenerClip(sonidoRocio);
        detenerClip(sonidoFlor);
        detenerClip(sonidoMurcielagoMuerto);
    }

    /**
     * Detiene un Clip si está reproduciéndose.
     *
     * @param clip sonido que se desea detener
     */
    private void detenerClip(Clip clip) {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    /**
     * Libera los recursos de audio utilizados.
     */
    public synchronized void liberarRecursos() {
        cerrarClip(sonidoInicio);
        cerrarClip(musicaJuego);
        cerrarClip(sonidoColision);
        cerrarClip(sonidoGameOver);
        cerrarClip(sonidoRocio);
        cerrarClip(sonidoFlor);
        cerrarClip(sonidoMurcielagoMuerto);
    }

    /**
     * Cierra un Clip y libera sus recursos.
     *
     * @param clip sonido que se desea cerrar
     */
    private void cerrarClip(Clip clip) {
        if (clip != null) {
            clip.stop();
            clip.close();
        }
    }
}