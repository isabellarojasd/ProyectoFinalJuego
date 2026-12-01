
package org.example.BACK;

import java.awt.BasicStroke;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Representa la estela generada por el movimiento DASH
 * de la luciernaga.
 *
 * Registra los segmentos recorridos por el personaje y permite
 * detectar colisiones entre la estela y los enemigos.
 *
 * Cada segmento permanece activo durante un segundo desde
 * el momento en que fue registrado.
 *
 * Esta clase pertenece al modelo y no depende de la interfaz grafica.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public class EstelaDash {

    // Duracion de cada segmento de la estela en milisegundos.
    private static final long DURACION_ESTELA = 1000;

    // Grosor de la zona de colision de la estela en pixeles.
    private static final float ANCHO_ESTELA = 28f;

    // Segmentos que conforman el recorrido del DASH.
    private final List<Tramo> tramos;

    // Ultima posicion registrada del personaje.
    private Point2D.Double ultimaPosicion;

    /**
     * Construye una estela vacia.
     */
    public EstelaDash() {

        this.tramos = new ArrayList<>();
        this.ultimaPosicion = null;
    }

    /**
     * Inicia el registro de una nueva trayectoria.
     *
     * Elimina los segmentos anteriores y establece la posicion
     * inicial desde la cual comenzara el recorrido.
     *
     * @param x posicion horizontal del personaje.
     * @param y posicion vertical del personaje.
     * @param ancho ancho del personaje.
     * @param alto alto del personaje.
     */
    public void iniciar(int x, int y, int ancho, int alto) {

        limpiar();

        double centroX = x + ancho / 2.0;
        double centroY = y + alto / 2.0;

        ultimaPosicion = new Point2D.Double(centroX, centroY);
    }

    /**
     * Registra una nueva posicion del personaje durante el DASH.
     *
     * Genera un segmento entre la ultima posicion registrada
     * y la posicion actual.
     *
     * @param x posicion horizontal del personaje.
     * @param y posicion vertical del personaje.
     * @param ancho ancho del personaje.
     * @param alto alto del personaje.
     */
    public void registrarPosicion(int x, int y, int ancho, int alto) {

        if (ultimaPosicion == null) {
            iniciar(x, y, ancho, alto);
            return;
        }

        double centroX = x + ancho / 2.0;
        double centroY = y + alto / 2.0;

        Point2D.Double nuevaPosicion =
                new Point2D.Double(centroX, centroY);

        long tiempoActual = System.currentTimeMillis();

        // Evita registrar segmentos sin desplazamiento.
        if (ultimaPosicion.distance(nuevaPosicion) > 0) {

            tramos.add(new Tramo(
                    ultimaPosicion,
                    nuevaPosicion,
                    tiempoActual
            ));
        }

        ultimaPosicion = nuevaPosicion;

        eliminarTramosExpirados(tiempoActual);
    }

    /**
     * Comprueba si existe algun segmento activo en la estela.
     *
     * @return true si la estela contiene segmentos vigentes.
     */
    public boolean estaActiva() {

        eliminarTramosExpirados(System.currentTimeMillis());

        return !tramos.isEmpty();
    }

    /**
     * Comprueba si un objeto entra en contacto con la estela.
     *
     * La deteccion utiliza el grosor configurado para representar
     * una zona de colision alrededor de cada segmento.
     *
     * @param limites rectangulo que representa los limites del objeto.
     * @return true si existe interseccion con algun segmento activo.
     */
    public boolean colisionaCon(Rectangle limites) {

        if (limites == null) {
            return false;
        }

        eliminarTramosExpirados(System.currentTimeMillis());

        BasicStroke grosor = new BasicStroke(
                ANCHO_ESTELA,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        );

        for (Tramo tramo : tramos) {

            Shape zonaColision = grosor.createStrokedShape(
                    tramo.getLinea()
            );

            if (zonaColision.intersects(limites)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Elimina los segmentos cuya duracion ha finalizado.
     *
     * @param tiempoActual instante actual en milisegundos.
     */
    private void eliminarTramosExpirados(long tiempoActual) {

        Iterator<Tramo> iterador = tramos.iterator();

        while (iterador.hasNext()) {

            Tramo tramo = iterador.next();

            if (tiempoActual - tramo.getTiempoCreacion()
                    >= DURACION_ESTELA) {

                iterador.remove();
            }
        }
    }

    /**
     * Elimina todos los segmentos y reinicia el registro
     * de posiciones de la estela.
     */
    public void limpiar() {

        tramos.clear();
        ultimaPosicion = null;
    }

    /**
     * Representa un segmento individual del recorrido.
     *
     * Almacena sus posiciones inicial y final, junto con
     * el instante en que fue creado.
     */
    private static class Tramo {

        private final Line2D.Double linea;
        private final long tiempoCreacion;

        /**
         * Construye un segmento de la trayectoria.
         *
         * @param inicio posicion inicial del segmento.
         * @param fin posicion final del segmento.
         * @param tiempoCreacion instante de creacion.
         */
        private Tramo(
                Point2D.Double inicio,
                Point2D.Double fin,
                long tiempoCreacion
        ) {

            this.linea = new Line2D.Double(inicio, fin);
            this.tiempoCreacion = tiempoCreacion;
        }

        /**
         * Obtiene la linea que representa el segmento.
         *
         * @return linea geometrica del recorrido.
         */
        private Line2D.Double getLinea() {
            return linea;
        }

        /**
         * Obtiene el instante en que se creo el segmento.
         *
         * @return tiempo de creacion en milisegundos.
         */
        private long getTiempoCreacion() {
            return tiempoCreacion;
        }
    }
}
