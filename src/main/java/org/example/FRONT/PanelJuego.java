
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
 * Panel encargado de representar visualmente los elementos del juego.
 *
 * No controla el movimiento ni aplica las reglas del juego.
 * Recibe los elementos visuales y los datos del marcador desde
 * el controlador y se encarga de dibujarlos mediante paintComponent.
 *
 * También administra la selección de sprites y las transiciones
 * entre las diferentes animaciones de la luciérnaga.
 *
 * Incluye las animaciones de carrera, vuelo dorado, reposo y dash.
 */
public class PanelJuego extends JPanel {

    /**
     * Radio de visibilidad de la luciérnaga cuando el modo dorado
     * no se encuentra activo.
     */
    private static final float RADIO_VISION = 165f;

    /**
     * Tiempo en milisegundos que permanece visible cada cuadro
     * de las animaciones.
     */
    private static final int MS_POR_CUADRO = 150;

    /**
     * Factor de escala utilizado para aumentar el tamaño visual
     * de la luciérnaga sin modificar sus dimensiones lógicas.
     */
    private static final float ESCALA_LUCIERNAGA = 2.0f;

    // Aumento visual del 40 % para los objetos recolectables.
    private static final float ESCALA_ITEMS = 1.4f;

    /**
     * Duración de cada cuadro del aleteo de los murciélagos (ms).
     */
    private static final int MS_POR_CUADRO_MURCIELAGO = 70;

    /**
     * Tamaño con el que se dibuja el sprite del murciélago (px).
     * El área de colisión no cambia; solo se agranda el dibujo.
     */
    private static final int TAMANO_MURCIELAGO = 64;

    /**
     * Imagen de fondo utilizada para representar el escenario.
     */
    private final BufferedImage fondo =
            Recursos.imagen("Luciernaga/Fondo/fondo.jpeg");

    /**
     * Imagen utilizada para representar las vidas del jugador.
     */
    private final SpriteAnimado corazon =
            new SpriteAnimado(
                    Recursos.cuadros("Luciernaga/Corazon/corazon", 8),
                    120
            );

    private final BufferedImage arbusto =
            Recursos.imagen("Luciernaga/Arbusto/arbusto.png");

    private final SpriteAnimado polen =
            new SpriteAnimado(
                    Recursos.cuadros("Luciernaga/Polen/polen", 8),
                    140
            );

    private final SpriteAnimado rocio =
            new SpriteAnimado(
                    Recursos.cuadros("Luciernaga/Rocio/rocio", 8),
                    140
            );

    private final SpriteAnimado florSolar =
            new SpriteAnimado(
                    Recursos.cuadros("Luciernaga/FlorSolar/flor_solar", 8),
                    140
            );

    private final SpriteAnimado estelaDash =
            new SpriteAnimado(
                    Recursos.cuadros("Luciernaga/Estela/estela_dash", 8),
                    55
            );

    /**
     * Animación de reposo de la luciérnaga.
     * Contiene ocho cuadros que representan su respiración.
     */
    private final SpriteAnimado luciernagaReposo =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/reposo/frame", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación de carrera de la luciérnaga hacia la derecha.
     */
    private final SpriteAnimado correrDerecha =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/correr/derecha/correr", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación de carrera de la luciérnaga hacia la izquierda.
     */
    private final SpriteAnimado correrIzquierda =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/correr/izquierda/correr", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación de carrera de la luciérnaga hacia el frente.
     */
    private final SpriteAnimado correrFrente =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/correr/frente/correr", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación de carrera de la luciérnaga hacia atrás.
     */
    private final SpriteAnimado correrEspalda =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/correr/espalda/correr", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación de vuelo dorado de la luciérnaga hacia la derecha.
     */
    private final SpriteAnimado volarDerecha =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/volar/derecha/volar", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación de vuelo dorado de la luciérnaga hacia la izquierda.
     */
    private final SpriteAnimado volarIzquierda =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/volar/izquierda/volar", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación de vuelo dorado de la luciérnaga hacia el frente.
     */
    private final SpriteAnimado volarFrente =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/volar/frente/volar", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación de vuelo dorado de la luciérnaga hacia atrás.
     */
    private final SpriteAnimado volarEspalda =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/volar/espalda/volar", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación del dash de la luciérnaga hacia la derecha.
     */
    private final SpriteAnimado dashDerecha =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/dash/derecha/dash", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación del dash de la luciérnaga hacia la izquierda.
     */
    private final SpriteAnimado dashIzquierda =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/dash/izquierda/dash", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación del dash de la luciérnaga hacia el frente.
     */
    private final SpriteAnimado dashFrente =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/dash/frente/dash", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación del dash de la luciérnaga hacia atrás.
     */
    private final SpriteAnimado dashEspalda =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/dash/espalda/dash", 8),
                    MS_POR_CUADRO
            );

    /**
     * Animación de los murciélagos volando hacia la derecha.
     */
    private final SpriteAnimado murcielagoDerecha =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/Murcielago/derecha/murcielago", 8),
                    MS_POR_CUADRO_MURCIELAGO
            );

    /**
     * Animación de los murciélagos volando hacia la izquierda.
     */
    private final SpriteAnimado murcielagoIzquierda =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/Murcielago/izquierda/murcielago", 8),
                    MS_POR_CUADRO_MURCIELAGO
            );

    /**
     * Animación de los murciélagos volando hacia abajo (de frente).
     */
    private final SpriteAnimado murcielagoFrente =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/Murcielago/frontal/murcielago", 8),
                    MS_POR_CUADRO_MURCIELAGO
            );

    /**
     * Animación de los murciélagos volando hacia arriba (de espalda).
     */
    private final SpriteAnimado murcielagoEspalda =
            new SpriteAnimado(
                    Recursos.cuadros(
                            "Luciernaga/Murcielago/espalda/murcielago", 8),
                    MS_POR_CUADRO_MURCIELAGO
            );

    /**
     * Lista de elementos visuales que deben representarse
     * en el escenario.
     */
    private volatile List<ElementoVisual> elementos =
            new ArrayList<>();

    /**
     * Nombre del jugador que se muestra en el marcador.
     */
    private volatile String nombre = "";

    /**
     * Puntaje actual del jugador.
     */
    private volatile int puntaje;

    /**
     * Cantidad de vidas restantes del jugador.
     */
    private volatile int vidas = 3;

    /**
     * Tiempo transcurrido de la partida en segundos.
     */
    private volatile int segundos;

    /**
     * Tiempo restante del poder dorado en segundos.
     */
    private volatile int segundosPowerUp;

    /**
     * Indica si el poder dorado se encuentra activo.
     */
    private volatile boolean dorada;

    /**
     * Indica si la luciérnaga está ejecutando un dash.
     */
    private volatile boolean dashActivo;

    /**
     * Orientación visual actual de la luciérnaga.
     *
     * Los valores permitidos son derecha, izquierda,
     * frente y espalda.
     */
    private volatile String orientacionLuciernaga = "frente";

    /**
     * Dirección en la que se está ejecutando el dash.
     *
     * Los valores permitidos son derecha, izquierda,
     * frente y espalda.
     */
    private volatile String orientacionDash = "frente";

    /**
     * Identificador de la animación que se está reproduciendo
     * actualmente.
     *
     * Permite detectar los cambios de estado visual y reiniciar
     * los cuadros de la animación correspondiente.
     */
    private volatile String animacionActual = "";

    /**
     * Crea el panel de juego y configura sus dimensiones iniciales,
     * su fondo y la posibilidad de recibir el enfoque del teclado.
     */
    public PanelJuego() {
        setPreferredSize(new java.awt.Dimension(800, 600));
        setBackground(Estilo.FONDO);
        setFocusable(true);
    }

    /**
     * Actualiza la lista de elementos que deben dibujarse
     * en el escenario.
     *
     * Se almacena una copia de la lista recibida para evitar
     * depender de modificaciones externas.
     *
     * @param nuevos lista actualizada de elementos visuales
     */
    public void setElementos(List<ElementoVisual> nuevos) {
        this.elementos = new ArrayList<>(nuevos);
    }

    /**
     * Actualiza la información que se representa en el marcador.
     *
     * @param nombre nombre del jugador
     * @param puntaje puntaje actual
     * @param vidas cantidad de vidas restantes
     * @param segundos tiempo transcurrido de la partida
     * @param dorada indica si el poder dorado está activo
     * @param segundosPowerUp tiempo restante del poder dorado
     */
    public void setMarcador(
            String nombre,
            int puntaje,
            int vidas,
            int segundos,
            boolean dorada,
            int segundosPowerUp
    ) {
        this.nombre = nombre;
        this.puntaje = puntaje;
        this.vidas = vidas;
        this.segundos = segundos;
        this.dorada = dorada;
        this.segundosPowerUp = segundosPowerUp;
    }

    /**
     * Actualiza la orientación visual de la luciérnaga.
     *
     * La orientación se utiliza para seleccionar la animación
     * de carrera o vuelo correspondiente.
     *
     * @param orientacion dirección visual del personaje:
     *                    derecha, izquierda, frente o espalda
     * @throws IllegalArgumentException si la orientación
     *                                  no corresponde a un valor permitido
     */
    public void setOrientacionLuciernaga(String orientacion) {

        if (orientacion == null) {
            return;
        }

        switch (orientacion) {

            case "derecha":
            case "izquierda":
            case "frente":
            case "espalda":
                this.orientacionLuciernaga = orientacion;
                break;

            default:
                throw new IllegalArgumentException(
                        "Orientación no válida: " + orientacion
                );
        }
    }

    /**
     * Actualiza el estado visual del dash.
     *
     * Cuando el dash comienza o termina, se reinicia la selección
     * de animación para que la transición visual sea correcta.
     *
     * @param activo indica si el dash está activo
     */
    public void setDashActivo(boolean activo) {

        if (this.dashActivo != activo) {
            this.dashActivo = activo;
            this.animacionActual = "";
            repaint();
        }
    }

    /**
     * Actualiza la dirección en la que se ejecuta el dash.
     *
     * Solo reinicia la selección de animación cuando la dirección
     * realmente cambia y el dash se encuentra activo.
     *
     * Esto evita que la animación vuelva al primer cuadro
     * si el controlador envía repetidamente la misma orientación.
     *
     * @param orientacion dirección del dash:
     *                    derecha, izquierda, frente o espalda
     * @throws IllegalArgumentException si la orientación
     *                                  no corresponde a un valor permitido
     */
    public void setOrientacionDash(String orientacion) {

        if (orientacion == null) {
            return;
        }

        switch (orientacion) {

            case "derecha":
            case "izquierda":
            case "frente":
            case "espalda":

                if (!this.orientacionDash.equals(orientacion)) {

                    this.orientacionDash = orientacion;

                    if (dashActivo) {
                        this.animacionActual = "";
                    }

                    repaint();
                }
                break;

            default:
                throw new IllegalArgumentException(
                        "Orientación de dash no válida: " + orientacion
                );
        }
    }

    /**
     * Dibuja el escenario, los elementos visuales, la niebla
     * y el marcador del jugador.
     *
     * Configura el suavizado de imágenes y texto para mejorar
     * la calidad de la representación gráfica.
     *
     * @param g contexto gráfico utilizado para dibujar el panel
     */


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

        // Dibujo del fondo del escenario.
        g2.drawImage(
                fondo,
                0,
                0,
                getWidth(),
                getHeight(),
                null
        );

        // Dibujo de la estela durante el DASH.
        dibujarEstelaDash(g2);

        // Dibujo de los elementos visuales.
        for (ElementoVisual e : elementos) {

            BufferedImage sprite = spriteDe(e);

            if (e.getTipo() == TipoElemento.LUCIERNAGA) {

                if (!e.isEnMovimiento() && !dorada && !dashActivo) {

                    // Tamaño visual de reposo, conservando proporciones.
                    int altoReposo = Math.round(
                            e.getAlto() * ESCALA_LUCIERNAGA * 2.0f
                    );

                    int anchoReposo = Math.round(
                            altoReposo * 146f / 321f
                    );

                    // Conservación del centro del personaje.
                    int centroX = e.getX() + e.getAncho() / 2;
                    int centroY = e.getY() + e.getAlto() / 2;

                    int x = centroX - anchoReposo / 2;
                    int y = centroY - altoReposo / 2;

                    // Recorte del espacio transparente del sprite.
                    g2.drawImage(
                            sprite,
                            x,
                            y,
                            x + anchoReposo,
                            y + altoReposo,
                            87, 44,
                            233, 365,
                            null
                    );

                } else {

                    // Movimiento, vuelo y DASH conservan su escala actual.
                    int ancho = Math.round(
                            e.getAncho() * ESCALA_LUCIERNAGA
                    );

                    int alto = Math.round(
                            e.getAlto() * ESCALA_LUCIERNAGA
                    );

                    int x = e.getX() - (ancho - e.getAncho()) / 2;
                    int y = e.getY() - (alto - e.getAlto()) / 2;

                    g2.drawImage(
                            sprite,
                            x,
                            y,
                            ancho,
                            alto,
                            null
                    );
                }

            } else if (e.getTipo() == TipoElemento.MURCIELAGO) {

                // Dibujo del murciélago.
                int x = e.getX() + (e.getAncho() - TAMANO_MURCIELAGO) / 2;
                int y = e.getY() + (e.getAlto() - TAMANO_MURCIELAGO) / 2;

                g2.drawImage(
                        sprite,
                        x,
                        y,
                        TAMANO_MURCIELAGO,
                        TAMANO_MURCIELAGO,
                        null
                );

            } else if (
                    e.getTipo() == TipoElemento.POLEN
                            || e.getTipo() == TipoElemento.ROCIO
                            || e.getTipo() == TipoElemento.FLOR_SOLAR
            ) {

                // Aumento visual del 40 % de los objetos.
                int ancho = Math.round(
                        e.getAncho() * ESCALA_ITEMS
                );

                int alto = Math.round(
                        e.getAlto() * ESCALA_ITEMS
                );

                int x = e.getX() - (ancho - e.getAncho()) / 2;
                int y = e.getY() - (alto - e.getAlto()) / 2;

                g2.drawImage(
                        sprite,
                        x,
                        y,
                        ancho,
                        alto,
                        null
                );

            } else {

                // Los demás elementos conservan su tamaño original.
                g2.drawImage(
                        sprite,
                        e.getX(),
                        e.getY(),
                        e.getAncho(),
                        e.getAlto(),
                        null
                );
            }
        }

        dibujarNiebla(g2);
        dibujarMarcador(g2);
    }



    /**
     * Dibuja la animación de la estela mientras el DASH está activo.
     */
    private void dibujarEstelaDash(Graphics2D g2) {

        if (!dashActivo) {
            return;
        }

        for (ElementoVisual elemento : elementos) {

            if (elemento.getTipo() == TipoElemento.LUCIERNAGA) {

                int ancho = elemento.getAncho() * 3;
                int alto = elemento.getAlto() * 3;

                int x = elemento.getX() - elemento.getAncho();
                int y = elemento.getY() - elemento.getAlto();

                g2.drawImage(
                        estelaDash.getCuadroActual(),
                        x,
                        y,
                        ancho,
                        alto,
                        null
                );

                break;
            }
        }
    }

    /**
     * Dibuja el efecto de niebla alrededor de la luciérnaga.
     *
     * La visibilidad aumenta progresivamente hacia el centro
     * del personaje. Cuando el poder dorado está activo,
     * la niebla no se dibuja.
     *
     * @param g2 contexto gráfico utilizado para dibujar la niebla
     */
    private void dibujarNiebla(Graphics2D g2) {

        if (dorada) {
            return;
        }

        ElementoVisual luciernagaActual = null;

        // Identificación de la posición de la luciérnaga.
        for (ElementoVisual elemento : elementos) {

            if (elemento.getTipo() == TipoElemento.LUCIERNAGA) {
                luciernagaActual = elemento;
                break;
            }
        }

        if (luciernagaActual == null) {
            return;
        }

        // Cálculo del centro de la luciérnaga.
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

    /**
     * Selecciona el sprite que corresponde al elemento visual.
     *
     * Para la luciérnaga determina la animación según su estado
     * de movimiento, orientación, dash y activación del poder dorado.
     * Para los murciélagos usa la orientación hacia donde vuelan.
     *
     * El poder dorado conserva la prioridad sobre las demás animaciones.
     *
     * @param e elemento visual que se desea representar
     * @return imagen correspondiente al elemento visual
     */
    private BufferedImage spriteDe(ElementoVisual e) {

        switch (e.getTipo()) {

            case LUCIERNAGA:

                // Durante el poder dorado se utiliza la animación de vuelo.
                if (dorada) {

                    switch (orientacionLuciernaga) {

                        case "derecha":
                            return reproducirAnimacion(
                                    "VOLAR_DERECHA",
                                    volarDerecha
                            );

                        case "izquierda":
                            return reproducirAnimacion(
                                    "VOLAR_IZQUIERDA",
                                    volarIzquierda
                            );

                        case "espalda":
                            return reproducirAnimacion(
                                    "VOLAR_ESPALDA",
                                    volarEspalda
                            );

                        case "frente":
                        default:
                            return reproducirAnimacion(
                                    "VOLAR_FRENTE",
                                    volarFrente
                            );
                    }
                }

                // El dash tiene prioridad sobre correr y reposo.
                if (dashActivo) {

                    switch (orientacionDash) {

                        case "derecha":
                            return reproducirAnimacion(
                                    "DASH_DERECHA",
                                    dashDerecha
                            );

                        case "izquierda":
                            return reproducirAnimacion(
                                    "DASH_IZQUIERDA",
                                    dashIzquierda
                            );

                        case "espalda":
                            return reproducirAnimacion(
                                    "DASH_ESPALDA",
                                    dashEspalda
                            );

                        case "frente":
                        default:
                            return reproducirAnimacion(
                                    "DASH_FRENTE",
                                    dashFrente
                            );
                    }
                }

                // Selección de la animación de reposo.
                if (!e.isEnMovimiento()) {
                    return reproducirAnimacion(
                            "REPOSO",
                            luciernagaReposo
                    );
                }

                // Selección de la animación de carrera según la orientación.
                switch (orientacionLuciernaga) {

                    case "derecha":
                        return reproducirAnimacion(
                                "CORRER_DERECHA",
                                correrDerecha
                        );

                    case "izquierda":
                        return reproducirAnimacion(
                                "CORRER_IZQUIERDA",
                                correrIzquierda
                        );

                    case "espalda":
                        return reproducirAnimacion(
                                "CORRER_ESPALDA",
                                correrEspalda
                        );

                    case "frente":
                    default:
                        return reproducirAnimacion(
                                "CORRER_FRENTE",
                                correrFrente
                        );
                }

            case MURCIELAGO:

                switch (e.getOrientacion()) {

                    case "derecha":
                        return murcielagoDerecha.getCuadroActual();

                    case "izquierda":
                        return murcielagoIzquierda.getCuadroActual();

                    case "espalda":
                        return murcielagoEspalda.getCuadroActual();

                    case "frente":
                    default:
                        return murcielagoFrente.getCuadroActual();
                }

            case POLEN:
                return polen.getCuadroActual();

            case ROCIO:
                return rocio.getCuadroActual();

            case FLOR_SOLAR:
                return florSolar.getCuadroActual();

            case ARBUSTO:
                return arbusto;

            default:
                return arbusto;
        }
    }

    /**
     * Reproduce una animación y reinicia sus cuadros cuando
     * cambia el estado visual del personaje.
     *
     * Evita que una animación nueva comience desde un cuadro
     * intermedio de una reproducción anterior.
     *
     * @param nombre identificador de la animación seleccionada
     * @param animacion objeto que administra los cuadros de animación
     * @return cuadro actual de la animación seleccionada
     */
    private BufferedImage reproducirAnimacion(
            String nombre,
            SpriteAnimado animacion
    ) {

        if (!nombre.equals(animacionActual)) {

            animacion.reiniciar();
            animacionActual = nombre;
        }

        return animacion.getCuadroActual();
    }

    /**
     * Dibuja la información del jugador en la interfaz.
     *
     * Representa el nombre, el puntaje, el tiempo transcurrido,
     * las vidas restantes y el tiempo del poder dorado cuando
     * se encuentra activo.
     *
     * @param g2 contexto gráfico utilizado para dibujar el marcador
     */
    private void dibujarMarcador(Graphics2D g2) {

        g2.setFont(new Font("SansSerif", Font.BOLD, 18));

        // Nombre del jugador.
        g2.setColor(Estilo.TEXTO);
        g2.drawString(nombre, 15, 28);

        // Puntaje actual.
        g2.setColor(Estilo.DORADO);
        g2.drawString("Puntaje: " + puntaje, 15, 54);

        // Tiempo transcurrido.
        g2.setColor(Estilo.TEXTO);
        g2.drawString("Tiempo: " + segundos + " s", 15, 80);

        // Representación gráfica de las vidas restantes.
        for (int i = 0; i < vidas; i++) {

            g2.drawImage(
                    corazon.getCuadroActual(),
                    getWidth() - 45 - i * 38,
                    10,
                    32,
                    32,
                    null
            );
        }

        // Indicador del tiempo restante del poder dorado.
        if (dorada) {

            g2.setColor(new Color(255, 215, 0));

            g2.drawString(
                    "¡Power-up! " + segundosPowerUp + " s",
                    getWidth() - 170,
                    66
            );
        }
    }
}
