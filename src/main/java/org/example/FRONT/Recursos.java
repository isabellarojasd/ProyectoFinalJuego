package org.example.FRONT;

import javax.imageio.ImageIO;
import javax.swing.JOptionPane;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Carga imágenes desde la carpeta {@code resources/imagenes} y las guarda en caché
 * para no leer el disco en cada cuadro.
 * <p>
 * La carpeta {@code resources} se busca automáticamente (sin importar desde dónde se
 * ejecute el programa). Si no se encuentra, se avisa una sola vez con una ventana que
 * lista los lugares revisados y se dibujan imágenes de reemplazo para que el juego
 * siga siendo visible.
 */
public final class Recursos {

    private static final String CARPETA = "imagenes/";
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static final List<String> REVISADOS = new ArrayList<>();
    private static boolean avisado;

    private Recursos() { }

    /**
     * Devuelve una imagen de la carpeta de recursos.
     *
     * @param nombre nombre del archivo, por ejemplo {@code "polen.png"}
     * @return la imagen cargada, o una imagen de reemplazo si no se encontró el archivo
     */

    public static BufferedImage imagen(String nombre) {
        BufferedImage img = CACHE.get(nombre);

        if (img == null) {

            // Primero busca el recurso dentro del classpath de Maven.
            try (java.io.InputStream recurso =
                         Recursos.class.getResourceAsStream("/Imagenes/" + nombre)) {

                if (recurso != null) {
                    img = ImageIO.read(recurso);
                }

            } catch (IOException e) {
                img = null;
            }

            // Si no está en Maven, conserva la búsqueda original de Isabella.
            if (img == null) {
                File archivo = ubicar(CARPETA + nombre);

                try {
                    img = archivo.exists() ? ImageIO.read(archivo) : null;
                } catch (IOException e) {
                    img = null;
                }
            }

            // Si no encuentra la imagen, utiliza su imagen de reemplazo.
            if (img == null) {
                avisarFalta(nombre);
                img = reemplazo(nombre);
            }

            CACHE.put(nombre, img);
        }

        return img;
    }


    /**
     * Carga una serie numerada de imágenes: {@code prefijo_1.png}, {@code prefijo_2.png}...
     *
     * @param prefijo  parte común del nombre, por ejemplo {@code "luciernaga"}
     * @param cantidad cuántos cuadros tiene la animación
     * @return arreglo con los cuadros en orden
     */
    public static BufferedImage[] cuadros(String prefijo, int cantidad) {
        BufferedImage[] arreglo = new BufferedImage[cantidad];
        for (int i = 0; i < cantidad; i++) {
            arreglo[i] = imagen(prefijo + "_" + (i + 1) + ".png");
        }
        return arreglo;
    }

    /**
     * Encuentra un archivo dentro de la carpeta {@code resources}. Revisa el directorio
     * de trabajo, sus carpetas padre (y las carpetas hijas de cada una) y luego lo mismo
     * desde donde están las clases compiladas.
     *
     * @param relativa ruta dentro de {@code resources}, por ejemplo {@code "sonidos/juego.wav"}
     * @return el archivo encontrado, o la ruta {@code resources/relativa} si no existe
     */
    public static File ubicar(String relativa) {
        File encontrado = buscar(new File(System.getProperty("user.dir")), relativa);
        if (encontrado == null) {
            try {
                File clases = new File(Recursos.class.getProtectionDomain()
                        .getCodeSource().getLocation().toURI());
                encontrado = buscar(clases, relativa);
            } catch (URISyntaxException | RuntimeException e) {
                encontrado = null;
            }
        }
        return encontrado != null ? encontrado : new File("resources/" + relativa);
    }

    private static File buscar(File desde, String relativa) {
        File actual = desde;
        for (int i = 0; i < 6 && actual != null; i++) {
            registrar(actual);
            File encontrado = buscarEnHijos(actual, relativa, 2);
            if (encontrado != null) {
                return encontrado;
            }
            actual = actual.getParentFile();
        }
        return null;
    }

    private static File buscarEnHijos(File carpeta, String relativa, int niveles) {
        File directo = new File(carpeta, "resources/" + relativa);
        if (directo.exists()) {
            return directo;
        }
        if (niveles > 0) {
            File[] hijos = carpeta.listFiles(File::isDirectory);
            if (hijos != null) {
                for (File hijo : hijos) {
                    File encontrado = buscarEnHijos(hijo, relativa, niveles - 1);
                    if (encontrado != null) {
                        return encontrado;
                    }
                }
            }
        }
        return null;
    }

    private static void registrar(File carpeta) {
        String ruta = carpeta.getAbsolutePath();
        if (!REVISADOS.contains(ruta)) {
            REVISADOS.add(ruta);
        }
    }

    private static void avisarFalta(String nombre) {
        System.err.println("No se encontró la imagen: " + nombre);
        if (avisado) {
            return;
        }
        avisado = true;
        StringBuilder sb = new StringBuilder();
        sb.append("No se encontró la carpeta \"resources\" con las imágenes.\n\n");
        sb.append("Debe estar junto a la carpeta \"src\" del proyecto, así:\n");
        sb.append("  ProyectoFinalJuego/src\n  ProyectoFinalJuego/resources/imagenes\n\n");
        sb.append("Carpetas donde se buscó:\n");
        for (String r : REVISADOS) {
            sb.append("  ").append(r).append('\n');
        }
        System.err.println(sb);
        if (!GraphicsEnvironment.isHeadless()) {
            JOptionPane.showMessageDialog(null, sb.toString(), "Faltan los recursos",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Dibuja una imagen de reemplazo sencilla según el nombre del archivo, para que el
     * juego se vea y se pueda probar aunque falten los archivos reales.
     */
    private static BufferedImage reemplazo(String nombre) {
        boolean esFondo = nombre.startsWith("fondo");
        int ancho = esFondo ? 800 : nombre.startsWith("murcielago") ? 80 : nombre.startsWith("logo") ? 220 : 56;
        int alto = esFondo ? 600 : nombre.startsWith("murcielago") ? 56 : nombre.startsWith("logo") ? 90 : 56;
        BufferedImage img = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (esFondo) {
            g.setPaint(new GradientPaint(0, 0, new Color(8, 12, 40), 0, alto, new Color(22, 40, 65)));
            g.fillRect(0, 0, ancho, alto);
        } else if (nombre.startsWith("logo")) {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, ancho, alto);
            g.setColor(new Color(0, 90, 60));
            g.drawRect(1, 1, ancho - 3, alto - 3);
            g.drawString("LOGO UAM", 70, 50);
        } else {
            g.setColor(colorDe(nombre));
            g.fillOval(8, 8, ancho - 16, alto - 16);
        }
        g.dispose();
        return img;
    }

    private static Color colorDe(String nombre) {

        if (nombre.startsWith("luciernaga_dorada")) {

            return new Color(255, 200, 0);

        } else if (nombre.startsWith("luciernaga")) {

            return new Color(190, 255, 90);

        } else if (nombre.startsWith("murcielago")) {

            return new Color(110, 70, 160);
        } else if (nombre.startsWith("polen")) {

            return new Color(255, 215, 60);
        } else if (nombre.startsWith("rocio")) {

            return new Color(110, 190, 255);
        } else if (nombre.startsWith("corazon")) {

            return new Color(255, 80, 110);
        }
        return new Color(255, 150, 30);
    }
}