package org.example.FRONT;

import java.awt.Point;
import java.awt.RadialGradientPaint;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel donde se dibuja el juego con {@code paintComponent}
 * <p>
 * No mueve nada ni aplica reglas: el controlador le entrega en cada cuadro la
 * lista de elementos y los datos del marcador, y luego llama a {@code repaint()}
 */
public class PanelJuego extends JPanel {

    /*
     * Atributo RADIO_VISION (uso interno de la clase).
     * Define el radio de visibilidad de la luciérnaga cuando no está
     * activo el modo dorado.
     */
    private static final float RADIO_VISION = 165f;

    /**
     * Atributo MS_POR_CUADRO (uso interno de la clase)
     */
    private static final int MS_POR_CUADRO = 150;

    /**
     * Atributo fondo (uso interno de la clase)
     */
    private final BufferedImage fondo = Recursos.imagen("fondo.png");

    /**
     * Atributo corazon (uso interno de la clase)
     */
    private final BufferedImage corazon = Recursos.imagen("corazon.png");

    /**
     * Atributo luciernaga (uso interno de la clase)
     */
    private final SpriteAnimado luciernaga = new SpriteAnimado(Recursos.cuadros("luciernaga", 3), MS_POR_CUADRO);

    /**
     * Atributo luciernagaDorada (uso interno de la clase)
     */
    private final SpriteAnimado luciernagaDorada = new SpriteAnimado(Recursos.cuadros("luciernaga_dorada", 3), MS_POR_CUADRO);

    /** Atributo murcielago (uso interno de la clase)
     */
    private final SpriteAnimado murcielago = new SpriteAnimado(Recursos.cuadros("murcielago", 2), MS_POR_CUADRO);

    /**
     * Atributo polen (uso interno de la clase)
     */
    private final BufferedImage polen = Recursos.imagen("polen.png");

    /**
     * Atributo rocio (uso interno de la clase)
     */
    private final BufferedImage rocio = Recursos.imagen("rocio.png");

    /**
     * Atributo florSolar (uso interno de la clase)
     */
    private final BufferedImage florSolar = Recursos.imagen("flor_solar.png");

    /**
     * Atributo elementos (uso interno de la clase)
     */
    private volatile List<ElementoVisual> elementos = new ArrayList<>();

    /**
     * Atributo nombre (uso interno de la clase)
     */
    private volatile String nombre = "";

    /**
     * Atributo puntaje (uso interno de la clase)
     */
    private volatile int puntaje;

    /**
     * Atributo vidas (uso interno de la clase)
     */
    private volatile int vidas = 3;

    /**
     * Atributo segundos (uso interno de la clase)
     */
    private volatile int segundos;

    /**
     * Atributo segundosPowerUp (uso interno de la clase)
     */
    private volatile int segundosPowerUp;

    /** Atributo dorada (uso interno de la clase)
     */
    private volatile boolean dorada;

    /**
     * Crea el panel de juego de 800x600
     */
    public PanelJuego() {
        setPreferredSize(new java.awt.Dimension(800, 600));
        setBackground(Estilo.FONDO);
        setFocusable(true);
    }

    /**
     * Entrega la lista de elementos a dibujar en el próximo cuadro
     * Se guarda una copia, así que es seguro llamarla desde el hilo del juego
     *
     * @param nuevos elementos visibles
     */
    public void setElementos(List<ElementoVisual> nuevos) {
        this.elementos = new ArrayList<>(nuevos);
    }

    /**
     * Actualiza los datos del marcador
     *
     * @param nombre          nombre del jugador
     * @param puntaje         puntos actuales
     * @param vidas           vidas restantes (0 a 3)
     * @param segundos        tiempo de juego transcurrido
     * @param dorada          {@code true} si el power-up está activo
     * @param segundosPowerUp segundos que le quedan al power-up
     */
    public void setMarcador(String nombre, int puntaje, int vidas, int segundos,
                            boolean dorada, int segundosPowerUp) {
        this.nombre = nombre;
        this.puntaje = puntaje;
        this.vidas = vidas;
        this.segundos = segundos;
        this.dorada = dorada;
        this.segundosPowerUp = segundosPowerUp;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        g2.drawImage(fondo, 0, 0, getWidth(), getHeight(), null);

        for (ElementoVisual e : elementos) {
            g2.drawImage(
                    spriteDe(e),
                    e.getX(),
                    e.getY(),
                    e.getAncho(),
                    e.getAlto(),
                    null
            );
        }

        dibujarNiebla(g2);
        dibujarMarcador(g2);
    }
    private void dibujarNiebla(Graphics2D g2) {

        // Durante el poder dorado se revela todo el escenario.
        if (dorada) {
            return;
        }

        ElementoVisual luciernagaActual = null;

        for (ElementoVisual elemento : elementos) {
            if (elemento.getTipo() == TipoElemento.LUCIERNAGA) {
                luciernagaActual = elemento;
                break;
            }
        }

        if (luciernagaActual == null) {
            return;
        }

        float centroX = luciernagaActual.getX()
                + luciernagaActual.getAncho() / 2f;

        float centroY = luciernagaActual.getY()
                + luciernagaActual.getAlto() / 2f;

        Graphics2D niebla = (Graphics2D) g2.create();

        float[] distancias = {0f, 0.70f, 1f};

        Color[] colores = {
                new Color(5, 8, 22, 0),
                new Color(5, 8, 22, 65),
                new Color(5, 8, 22, 245)
        };

        RadialGradientPaint luz = new RadialGradientPaint(
                new Point.Float(centroX, centroY),
                RADIO_VISION,
                distancias,
                colores
        );

        niebla.setPaint(luz);

        niebla.fillRect(
                0,
                0,
                getWidth(),
                getHeight()
        );

        niebla.dispose();
    }

    private BufferedImage spriteDe(ElementoVisual e) {
        switch (e.getTipo()) {
            case LUCIERNAGA: return dorada ? luciernagaDorada.getCuadroActual() : luciernaga.getCuadroActual();
            case MURCIELAGO: return murcielago.getCuadroActual();
            case POLEN: return polen;
            case ROCIO: return rocio;
            default: return florSolar;
        }
    }

    private void dibujarMarcador(Graphics2D g2) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.setColor(Estilo.TEXTO);
        g2.drawString(nombre, 15, 28);
        g2.setColor(Estilo.DORADO);
        g2.drawString("Puntaje: " + puntaje, 15, 54);
        g2.setColor(Estilo.TEXTO);
        g2.drawString("Tiempo: " + segundos + " s", 15, 80);

        for (int i = 0; i < vidas; i++) {
            g2.drawImage(corazon, getWidth() - 45 - i * 38, 10, 32, 32, null);
        }
        if (dorada) {
            g2.setColor(new Color(255, 215, 0));
            g2.drawString("¡Power-up! " + segundosPowerUp + " s", getWidth() - 170, 66);
        }
    }
}