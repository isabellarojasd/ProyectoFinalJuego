
package org.example.ARCHIVOS;

import org.example.BACK.Jugador;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;

/**
 * Gestiona el ranking de los tres mejores jugadores.
 * Guarda los resultados de forma persistente en un archivo.
 */
public class GestorRanking {

    private static final String ARCHIVO_RANKING = "ranking.txt";
    private static final int MAXIMO_JUGADORES = 3;

    private final GestorArchivos gestorArchivos;

    /**
     * Construye el gestor del ranking.
     */
    public GestorRanking() {
        this.gestorArchivos = new GestorArchivos();
    }

    /**
     * Guarda el resultado de un jugador y actualiza el ranking.
     *
     * @param jugador jugador cuyo resultado se desea guardar
     */
    public synchronized void guardarPuntaje(Jugador jugador) {
        if (jugador == null) {
            throw new IllegalArgumentException(
                    "El jugador no puede ser nulo."
            );
        }

        List<Jugador> ranking = obtenerRanking();

        ranking.add(jugador);

        ranking.sort(
                Comparator.comparingInt(Jugador::getPuntaje)
                        .reversed()
                        .thenComparingLong(Jugador::getTiempoJugado)
        );

        if (ranking.size() > MAXIMO_JUGADORES) {
            ranking = new ArrayList<>(
                    ranking.subList(0, MAXIMO_JUGADORES)
            );
        }

        guardarRanking(ranking);
    }

    /**
     * Obtiene los tres mejores resultados registrados.
     *
     * @return lista ordenada de jugadores
     */
    public synchronized List<Jugador> obtenerRanking() {
        List<Jugador> ranking = new ArrayList<>();

        List<String> lineas = gestorArchivos.leerLineas(
                ARCHIVO_RANKING
        );

        for (String linea : lineas) {
            try {
                String[] datos = linea.split("\\|", -1);

                if (datos.length != 3) {
                    continue;
                }

                String nombre = new String(
                        Base64.getDecoder().decode(datos[0]),
                        StandardCharsets.UTF_8
                );

                int puntaje = Integer.parseInt(datos[1]);
                long tiempo = Long.parseLong(datos[2]);

                if (nombre.isBlank() || puntaje < 0 || tiempo < 0) {
                    continue;
                }

                Jugador jugador = new Jugador(nombre);
                jugador.sumarPuntos(puntaje);
                jugador.setTiempoJugado(tiempo);

                ranking.add(jugador);

            } catch (IllegalArgumentException e) {
                System.err.println(
                        "Se ignoró un registro inválido del ranking."
                );
            }
        }

        ranking.sort(
                Comparator.comparingInt(Jugador::getPuntaje)
                        .reversed()
                        .thenComparingLong(Jugador::getTiempoJugado)
        );

        if (ranking.size() > MAXIMO_JUGADORES) {
            return new ArrayList<>(
                    ranking.subList(0, MAXIMO_JUGADORES)
            );
        }

        return ranking;
    }

    /**
     * Guarda la lista de resultados en el archivo.
     *
     * @param ranking resultados que se desean almacenar
     */
    private void guardarRanking(List<Jugador> ranking) {
        StringBuilder contenido = new StringBuilder();

        for (Jugador jugador : ranking) {
            String nombreCodificado = Base64.getEncoder()
                    .encodeToString(
                            jugador.getNombre().getBytes(StandardCharsets.UTF_8)
                    );

            contenido.append(nombreCodificado)
                    .append("|")
                    .append(jugador.getPuntaje())
                    .append("|")
                    .append(jugador.getTiempoJugado())
                    .append(System.lineSeparator());
        }

        gestorArchivos.guardarTexto(
                ARCHIVO_RANKING,
                contenido.toString()
        );
    }
}
