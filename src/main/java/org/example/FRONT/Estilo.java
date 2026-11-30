package org.example.FRONT;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/**
 * Colores, fuentes y métodos auxiliares para que todas las pantallas
 * tengan el mismo aspecto.
 */
public final class Estilo {

    /**
     * Azul noche de fondo.
     */
    public static final Color FONDO = new Color(10, 15, 40);
    /**
     * Amarillo luciérnaga para títulos.
     */
    public static final Color DORADO = new Color(255, 230, 120);
    /**
     * Color del texto normal.
     */
    public static final Color TEXTO = new Color(235, 235, 245);

    private Estilo() { }

    /**
     * Crea una etiqueta centrada con el estilo del juego.
     *
     * @param texto   contenido de la etiqueta
     * @param tamano  tamaño de la fuente
     * @param negrita {@code true} para negrita
     * @param color   color del texto
     * @return la etiqueta lista para agregar
     */
    public static JLabel etiqueta(String texto, int tamano, boolean negrita, Color color) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", negrita ? Font.BOLD : Font.PLAIN, tamano));
        l.setForeground(color);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    /**
     * Crea un botón con el estilo del juego.
     *
     * @param texto texto del botón
     * @return el botón
     */
    public static JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font("SansSerif", Font.BOLD, 16));
        b.setBackground(new Color(255, 214, 80));
        b.setForeground(new Color(30, 25, 10));
        b.setFocusPainted(false);
        return b;
    }
}