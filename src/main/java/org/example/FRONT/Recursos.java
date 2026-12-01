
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
import java.io.InputStream;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gestiona la carga y el almacenamiento en caché de las imágenes
 * utilizadas por la interfaz gráfica del juego.
 *
 * Busca los recursos primero en el classpath de Maven y, si no los
 * encuentra, intenta localizarlos directamente en el sistema de archivos.
 *
 * Las imágenes cargadas se almacenan en caché para evitar lecturas
 * repetidas del disco durante la ejecución del juego.
 *
 * Si un recurso no está disponible, genera una imagen de reemplazo
 * para permitir que el juego continúe siendo visible y pueda probarse.
 */
public final class Recursos {

    /**
     * Carpeta que contiene las imágenes dentro de los recursos
     * del proyecto.
     */
    private static final String CARPETA = "Imagenes/";

    /**
     * Almacena las imágenes cargadas para evitar leerlas nuevamente.
     *
     * La clave corresponde al nombre relativo del archivo.
     */
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    /**
     * Registra las carpetas en las que se ha intentado localizar
     * la carpeta de recursos.
     */
    private static final List<String> REVISADOS = new ArrayList<>();

    /**
     * Indica si ya se mostró el aviso de recursos faltantes.
     */
    private static boolean avisado;

    /**
     * Constructor privado para impedir la creación de instancias.
     *
     * Esta clase proporciona únicamente métodos estáticos.
     */
    private Recursos() {
    }

    /**
     * Obtiene una imagen desde la carpeta de recursos.
     *
     * Primero consulta la caché. Si la imagen no está almacenada,
     * intenta cargarla desde el classpath de Maven y posteriormente
     * desde el sistema de archivos.
     *
     * Si no encuentra el archivo, genera una imagen de reemplazo.
     *
     * @param nombre ruta relativa y nombre del archivo de imagen
     * @return imagen cargada o imagen de reemplazo
     */
    public static BufferedImage imagen(String nombre) {

        BufferedImage img = CACHE.get(nombre);

        if (img == null) {

            // Primero busca el recurso dentro del classpath de Maven.
            try (InputStream recurso =
                         Recursos.class.getResourceAsStream("/Imagenes/" + nombre)) {

                if (recurso != null) {
                    img = ImageIO.read(recurso);
                }

            } catch (IOException e) {
                img = null;
            }

            // Si no está en Maven, intenta localizarlo en el sistema de archivos.
            if (img == null) {

                File archivo = ubicar(CARPETA + nombre);

                try {
                    img = archivo.exists() ? ImageIO.read(archivo) : null;
                } catch (IOException e) {
                    img = null;
                }
            }

            // Si no encuentra la imagen, utiliza una imagen de reemplazo.
            if (img == null) {
                avisarFalta(nombre);
                img = reemplazo(nombre);
            }

            // Guarda la imagen para futuras consultas.
            CACHE.put(nombre, img);
        }

        return img;
    }

    /**
     * Carga una secuencia numerada de imágenes que componen
     * una animación.
     *
     * Los archivos deben seguir el formato:
     * prefijo_1.png, prefijo_2.png, prefijo_3.png, etc.
     *
     * @param prefijo parte común del nombre de los archivos
     * @param cantidad cantidad de cuadros que se deben cargar
     * @return arreglo de imágenes ordenadas para la animación
     * @throws IllegalArgumentException si el prefijo es nulo
     * o la cantidad no es positiva
     */
    public static BufferedImage[] cuadros(String prefijo, int cantidad) {

        if (prefijo == null || prefijo.isBlank()) {
            throw new IllegalArgumentException(
                    "El prefijo de los cuadros no puede estar vacío."
            );
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de cuadros debe ser mayor que cero."
            );
        }

        BufferedImage[] arreglo = new BufferedImage[cantidad];

        for (int i = 0; i < cantidad; i++) {
            arreglo[i] = imagen(prefijo + "_" + (i + 1) + ".png");
        }

        return arreglo;
    }

    /**
     * Busca un archivo dentro de las carpetas de recursos del proyecto.
     *
     * Comprueba tanto la estructura tradicional resources como
     * la estructura utilizada por Maven: src/main/resources.
     *
     * Primero busca desde el directorio de ejecución y después
     * desde la ubicación de las clases compiladas.
     *
     * @param relativa ruta relativa del archivo dentro de los recursos
     * @return archivo encontrado o una ruta de referencia si no existe
     */
    public static File ubicar(String relativa) {

        File encontrado = buscar(
                new File(System.getProperty("user.dir")),
                relativa
        );

        if (encontrado == null) {

            try {

                File clases = new File(
                        Recursos.class.getProtectionDomain()
                                .getCodeSource()
                                .getLocation()
                                .toURI()
                );

                encontrado = buscar(clases, relativa);

            } catch (URISyntaxException | RuntimeException e) {
                encontrado = null;
            }
        }

        return encontrado != null
                ? encontrado
                : new File("src/main/resources/" + relativa);
    }

    /**
     * Busca un archivo recorriendo el directorio inicial,
     * sus carpetas padre y algunas carpetas hijas.
     *
     * @param desde carpeta desde la que comienza la búsqueda
     * @param relativa ruta relativa del archivo
     * @return archivo encontrado o null si no existe
     */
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

    /**
     * Busca un archivo dentro de una carpeta y sus subdirectorios.
     *
     * Comprueba las estructuras resources y src/main/resources.
     *
     * @param carpeta directorio donde comienza la búsqueda
     * @param relativa ruta relativa del archivo
     * @param niveles profundidad máxima de búsqueda en subdirectorios
     * @return archivo encontrado o null si no existe
     */
    private static File buscarEnHijos(
            File carpeta,
            String relativa,
            int niveles
    ) {

        // Estructura tradicional de recursos.
        File directo = new File(carpeta, "resources/" + relativa);

        if (directo.isFile()) {
            return directo;
        }

        // Estructura estándar de recursos de Maven.
        File maven = new File(
                carpeta,
                "src/main/resources/" + relativa
        );

        if (maven.isFile()) {
            return maven;
        }

        // Continúa buscando en los directorios hijos.
        if (niveles > 0) {

            File[] hijos = carpeta.listFiles(File::isDirectory);

            if (hijos != null) {

                for (File hijo : hijos) {

                    File encontrado = buscarEnHijos(
                            hijo,
                            relativa,
                            niveles - 1
                    );

                    if (encontrado != null) {
                        return encontrado;
                    }
                }
            }
        }

        return null;
    }

    /**
     * Registra una carpeta revisada durante la búsqueda de recursos.
     *
     * Evita almacenar varias veces la misma ruta.
     *
     * @param carpeta directorio que se ha revisado
     */
    private static void registrar(File carpeta) {

        String ruta = carpeta.getAbsolutePath();

        if (!REVISADOS.contains(ruta)) {
            REVISADOS.add(ruta);
        }
    }

    /**
     * Informa cuando no se encuentra un recurso gráfico.
     *
     * Muestra una advertencia una sola vez y registra en consola
     * el nombre de cada imagen faltante.
     *
     * @param nombre nombre del recurso que no se pudo cargar
     */
    private static void avisarFalta(String nombre) {

        System.err.println("No se encontró la imagen: " + nombre);

        if (avisado) {
            return;
        }

        avisado = true;

        StringBuilder sb = new StringBuilder();

        sb.append("No se encontró la carpeta \"Imagenes\" con las imágenes.\n\n");
        sb.append("Debe estar dentro de la carpeta de recursos del proyecto:\n");
        sb.append("  ProyectoFinalJuego/src/main/resources/Imagenes\n\n");
        sb.append("Carpetas donde se buscó:\n");

        for (String ruta : REVISADOS) {
            sb.append("  ").append(ruta).append('\n');
        }

        System.err.println(sb);

        if (!GraphicsEnvironment.isHeadless()) {

            JOptionPane.showMessageDialog(
                    null,
                    sb.toString(),
                    "Faltan los recursos",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    /**
     * Genera una imagen sencilla cuando no se encuentra el archivo
     * gráfico original.
     *
     * El aspecto del reemplazo depende del nombre del recurso.
     * Esto permite continuar probando la interfaz sin disponer
     * de todas las imágenes originales.
     *
     * @param nombre nombre del archivo que no se encontró
     * @return imagen generada para reemplazar el recurso faltante
     */
    private static BufferedImage reemplazo(String nombre) {

        boolean esFondo = nombre.startsWith("fondo");

        int ancho = esFondo
                ? 800
                : nombre.startsWith("murcielago")
                ? 80
                : nombre.startsWith("logo")
                ? 220
                : 56;

        int alto = esFondo
                ? 600
                : nombre.startsWith("murcielago")
                ? 56
                : nombre.startsWith("logo")
                ? 90
                : 56;

        BufferedImage img = new BufferedImage(
                ancho,
                alto,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = img.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        if (esFondo) {

            g.setPaint(
                    new GradientPaint(
                            0,
                            0,
                            new Color(8, 12, 40),
                            0,
                            alto,
                            new Color(22, 40, 65)
                    )
            );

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

    /**
     * Determina el color de una imagen de reemplazo según
     * el nombre del recurso faltante.
     *
     * @param nombre nombre del archivo de imagen
     * @return color representativo del elemento
     */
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
