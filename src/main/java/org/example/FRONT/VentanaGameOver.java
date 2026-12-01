package org.example.FRONT;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.util.List;

/**
 * Pantalla final: resultado de la partida y Top 3 del ranking.
 */
public class VentanaGameOver extends PanelFondo {

    /**
     * Atributo lblResultado (uso interno de la clase)
     */
    private final JLabel lblResultado = Estilo.etiqueta(" ", 22, false, Estilo.TEXTO);

    /**
     * Atributo lblTop (uso interno de la clase)
     */
    private final JLabel[] lblTop = new JLabel[3];

    /**
     * Atributo btnInicio (uso interno de la clase)
     */
    private final JButton btnInicio = Estilo.boton("Volver al inicio");

    /**
     * Crea la pantalla de Game Over
     */
    public VentanaGameOver() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(70, 0, 0, 0));

        add(Estilo.etiqueta("GAME OVER", 52, true, new Color(255, 100, 100)));
        add(javax.swing.Box.createVerticalStrut(25));
        add(lblResultado);
        add(javax.swing.Box.createVerticalStrut(35));
        add(Estilo.etiqueta("Top 3", 30, true, Estilo.DORADO));
        add(javax.swing.Box.createVerticalStrut(10));
        for (int i = 0; i < lblTop.length; i++) {
            lblTop[i] = Estilo.etiqueta(" ", 20, false, Estilo.TEXTO);
            add(lblTop[i]);
            add(javax.swing.Box.createVerticalStrut(6));
        }
        add(javax.swing.Box.createVerticalStrut(30));
        JPanel fila = new JPanel();
        fila.setOpaque(false);
        fila.add(btnInicio);
        add(fila);
    }

    /**
     * Muestra el resultado de la partida que acaba de terminar
     *
     * @param nombre   nombre del jugador
     * @param puntaje  puntos obtenidos
     * @param segundos tiempo que sobrevivió
     */
    public void setResultado(String nombre, int puntaje, int segundos) {
        lblResultado.setText(nombre + "  |  " + puntaje + " puntos  |  " + segundos + " s");
    }

    /**
     * Muestra el Top 3. Cada línea ya viene formateada por el controlador
     * @param lineas hasta tres líneas de texto; las que falten quedan vacías
     */
    public void setTop3(List<String> lineas) {
        for (int i = 0; i < lblTop.length; i++) {
            lblTop[i].setText(i < lineas.size() ? lineas.get(i) : " ");
        }
    }

    /**
     * Devuelve el elemento descrito a continuación
     *
     * @return botón que reinicia la aplicación sin cerrarla
     */
    public JButton getBtnInicio() { return btnInicio; }
}