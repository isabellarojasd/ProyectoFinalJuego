
package org.example.BACK;

/**
 * Representa un arbusto dentro del escenario de Luciérnaga Nocturna.
 *
 * Los arbustos funcionan como escondites para los murciélagos de tipo
 * EMBOSCADA. Esta clase administra la posición del escondite y mantiene
 * la referencia al murciélago que se encuentra oculto en él.
 *
 * La representación visual del arbusto será responsabilidad del FRONT.
 *
 * @author Equipo Luciernaga Nocturna
 * @version 1.0
 */
public class Arbusto extends ObjetoJuego {

    /**
     * Murciélago que se encuentra oculto en este arbusto.
     * Si el valor es null, el arbusto está desocupado.
     */
    private Murcielago murcielagoOculto;

    /**
     * Construye un arbusto en una posición y con unas dimensiones determinadas.
     *
     * @param x Coordenada horizontal del arbusto.
     * @param y Coordenada vertical del arbusto.
     * @param ancho Ancho del arbusto.
     * @param alto Alto del arbusto.
     */
    public Arbusto(int x, int y, int ancho, int alto) {
        super(x, y, ancho, alto);
        this.murcielagoOculto = null;
    }

    /**
     * Actualiza el estado del arbusto.
     *
     * Actualmente no necesita realizar movimientos ni actualizaciones
     * automáticas, ya que su función principal es servir como escondite.
     */
    @Override
    public void actualizar() {
        // El arbusto permanece estático durante la partida.
    }

    /**
     * Oculta un murciélago dentro del arbusto.
     *
     * El murciélago se posiciona en el centro del arbusto para que
     * posteriormente pueda utilizarlo como punto de emboscada.
     *
     * @param murcielago Murciélago que se desea ocultar.
     * @return true si el murciélago pudo ocultarse; false si el arbusto
     *         está ocupado o el murciélago no es válido.
     */
    public boolean ocultar(Murcielago murcielago) {

        if (murcielago == null || murcielagoOculto != null
                || !murcielago.isActivo()) {
            return false;
        }

        int posicionX = getX() + (getAncho() - murcielago.getAncho()) / 2;
        int posicionY = getY() + (getAlto() - murcielago.getAlto()) / 2;

        murcielago.setPosicion(posicionX, posicionY);
        murcielagoOculto = murcielago;

        return true;
    }

    /**
     * Libera el murciélago que estaba oculto en el arbusto.
     *
     * @return El murciélago liberado o null si el arbusto estaba vacío.
     */
    public Murcielago liberar() {

        Murcielago murcielagoLiberado = murcielagoOculto;
        murcielagoOculto = null;

        return murcielagoLiberado;
    }

    /**
     * Comprueba si el arbusto tiene un murciélago oculto.
     *
     * @return true si hay un murciélago oculto; false en caso contrario.
     */
    public boolean estaOcupado() {
        return murcielagoOculto != null;
    }

    /**
     * Obtiene el murciélago que se encuentra oculto en el arbusto.
     *
     * @return Murciélago oculto o null si el arbusto está vacío.
     */
    public Murcielago getMurcielagoOculto() {
        return murcielagoOculto;
    }
}
