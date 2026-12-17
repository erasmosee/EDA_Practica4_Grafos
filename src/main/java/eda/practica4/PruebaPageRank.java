package eda.practica4;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

import eda.practica4.codigoAnterior.Actor;
import eda.practica4.codigoAnterior.LectorPeliculasActores;
import eda.practica4.codigoAnterior.OrderedDoubleLinkedList;
import eda.practica4.codigoAnterior.Pelicula;
import eda.practica4.codigoAnterior.Utils;

/**
 * Mide el tiempo de buscarActores (PageRank + ordenacion) para grafos de
 * tamano creciente.
 */
public class PruebaPageRank {

    // Numero de tamanos de grafo distintos que se prueban.
    private static final int NUMERO_PRUEBAS = 20;
    // Ejecuciones medidas por cada tamano.
    private static final int REPETICION_CADA_PRUEBA = 500;
    // Ejecuciones previas que no se miden (calentamiento del JIT de Java).
    private static final int CALENTAMIENTO = 20;
    // Mostrar los primeros actores del ranking de cada tamano.
    private static final boolean MOSTRAR_EJEMPLO = false;
    private static final int ACTORES_EJEMPLO = 5;

    public static void main(String[] args) throws IOException {
        Utils.traza("programa", "iniciando programa");
        long tiempoPrograma = Utils.iniciarCronometro();
        OrderedDoubleLinkedList<Actor> actores = new OrderedDoubleLinkedList<>();
        OrderedDoubleLinkedList<Pelicula> peliculas = new OrderedDoubleLinkedList<>();

        String ruta = Utils.cargarPropiedad("datos.ruta");
        if (args.length > 0) {
            ruta = args[0];
        }
        int tamanioLote = 128;
        LectorPeliculasActores lector = new LectorPeliculasActores();
        lector.leerCarpeta(ruta, actores, peliculas, tamanioLote);
        System.out.println("Actores cargados (IDs unicos): " + actores.size());
        System.out.println("Peliculas cargadas: " + peliculas.size());

        // Grafo completo para saber cuantos actores hay en total y repartir
        // los tamanos de prueba sin pasarnos (si no, los ultimos se repetirian).
        Graph completo = new Graph();
        completo.crearGrafo(peliculas);
        int totalActores = completo.keys.length;
        System.out.println("Actores en el grafo completo: " + totalActores);
        System.out.println();

        System.out.println("Pruebas por tamano: " + REPETICION_CADA_PRUEBA
                + " (mas " + CALENTAMIENTO + " de calentamiento sin medir)");
        System.out.printf("%10s %12s %12s %14s %14s %14s%n",
                "V", "E", "Iteraciones", "Media (ms)", "Mediana (ms)", "Min (ms)");

        long sumaGlobal = 0;
        int medicionesGlobales = 0;

        for (int i = 0; i < NUMERO_PRUEBAS; i++) {
            int maxActores = (int) ((long) totalActores * (i + 1) / NUMERO_PRUEBAS);

            Graph grafo = new Graph();
            grafo.crearGrafo(peliculas, maxActores);
            ArrayList<String> nombresActores = new ArrayList<>(Arrays.asList(grafo.keys));

            for (int k = 0; k < CALENTAMIENTO; k++) {
                grafo.buscarActores(nombresActores);
            }

            long[] tiempos = new long[REPETICION_CADA_PRUEBA];
            long suma = 0;
            ArrayList<Par> encontrados = null;

            for (int k = 0; k < REPETICION_CADA_PRUEBA; k++) {
                long inicio = System.nanoTime();
                encontrados = grafo.buscarActores(nombresActores);
                tiempos[k] = System.nanoTime() - inicio;
                suma += tiempos[k];
            }

            Arrays.sort(tiempos);
            double mediaMs = suma / (double) REPETICION_CADA_PRUEBA / 1_000_000.0;
            double medianaMs = tiempos[REPETICION_CADA_PRUEBA / 2] / 1_000_000.0;
            double minimoMs = tiempos[0] / 1_000_000.0;

            System.out.printf("%10d %12d %12d %14.3f %14.3f %14.3f%n",
                    grafo.keys.length, grafo.numAristas(), grafo.iteraciones,
                    mediaMs, medianaMs, minimoMs);

            if (MOSTRAR_EJEMPLO) {
                for (int j = 0; j < Math.min(ACTORES_EJEMPLO, encontrados.size()); j++) {
                    Par actor = encontrados.get(j);
                    System.out.println("    " + (j + 1) + ". " + actor.actor
                            + " | PageRank: " + actor.pageRank);
                }
            }

            sumaGlobal += suma;
            medicionesGlobales += REPETICION_CADA_PRUEBA;
        }

        System.out.println();
        System.out.printf("Tiempo medio de todas las mediciones (ms): %.3f%n",
                sumaGlobal / (double) medicionesGlobales / 1_000_000.0);

        Utils.mostrarCronometro("programa", tiempoPrograma);
        Utils.traza("programa", "fin programa");
    }
}
