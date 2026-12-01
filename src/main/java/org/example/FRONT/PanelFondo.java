package org.example.FRONT;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Panel base de las pantallas de menú (bienvenida, nombre,
 * instrucciones y game over).
 *
 * Dibuja el mismo bosque nocturno del juego, con una capa oscura
 * encima para que los textos y botones se lean bien.
 */
public class PanelFondo extends JPanel {

    /**
     * Imagen del bosque nocturno.
     */
    private static final BufferedImage FONDO =
            Recursos.imagen("Luciernaga/Fondo/fondo.jpeg");
    /**
     * Capa oscura translúcida que mejora la lectura de los textos.
     */
    private static final Color VELO = new Color(4, 10, 28, 150);

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        g2.drawImage(FONDO, 0, 0, getWidth(), getHeight(), null);

        g2.setColor(VELO);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.dispose();
    }
}