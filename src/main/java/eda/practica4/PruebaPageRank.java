package eda.practica4;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

import eda.practica4.codigoAnterior.Actor;
import eda.practica4.codigoAnterior.LectorPeliculasActores;
import eda.practica4.codigoAnterior.OrderedDoubleLinkedList;
import eda.practica4.codigoAnterior.Pelicula;
import eda.practica4.codigoAnterior.Utils;

public class PruebaPageRank {

    private static final int NUMERO_PRUEBAS = 10;
    private static final int REPETICION_CADA_PRUEBA = 50;

    public static void main(String[] args) throws IOException {
        Utils.traza("programa", "iniciando programa");
        long tiempoPrograma = Utils.iniciarCronometro();
        OrderedDoubleLinkedList<Actor> actores = new OrderedDoubleLinkedList<>();
        OrderedDoubleLinkedList<Pelicula> peliculas = new OrderedDoubleLinkedList<>();

        String ruta = Utils.cargarPropiedad("datos.ruta");
        if (args.length > 0) {
            ruta = args[0];
        }
        int maxActores = 10000;
        double tiempoTotal = 0.0;
        int tamanioLote = 128;
        LectorPeliculasActores lector = new LectorPeliculasActores();
        lector.leerCarpeta(ruta, actores, peliculas, tamanioLote);
        System.out.println("Actores cargados (IDs unicos): " + actores.size());
        System.out.println("Peliculas cargadas: " + peliculas.size());

        for (int i = 0; i < NUMERO_PRUEBAS; i++) {

            Graph grafo = new Graph();
            grafo.crearGrafo(peliculas, maxActores + i * 10000);
            System.out.println("Actores incluidos en el grafo: " + grafo.keys.length);
            long tiempoMedio = 0;
            ArrayList<String> nombresActores = new ArrayList<>(Arrays.asList(grafo.keys));
            if (false) {
                System.out.println("Actores del grafo (nombres unicos): " + grafo.keys.length);
                System.out.println("Consulta: PageRank para los " + nombresActores.size() + " actores.");
                System.out.println();
            }
            for (int k = 0; k < REPETICION_CADA_PRUEBA; k++) {

                long tiempoPrueba = Utils.iniciarCronometro();
                HashMap<String, Double> ranking = grafo.pageRank();
                ArrayList<Par> encontrados = new ArrayList<>();
                for (String nombreActor : nombresActores) {
                    encontrados.add(new Par(nombreActor, ranking.get(nombreActor)));
                }
                Collections.sort(encontrados);

                long tiempo = Utils.devolverCronometro("tiempoPageRank", tiempoPrueba);

                Utils.traza("tiempoPageRank", "Prueba " + i + " " + (k + 1), false);
                Utils.mostrarCronometro("tiempoPageRank", tiempoPrueba, false);
                tiempoMedio += tiempo;

                if (false) {
                    System.out.println();

                    System.out.println("Ejemplo ejecucion (5 primeros actores):");

                    for (int j = 0; j < Math.min(5, encontrados.size()); j++) {
                        Par actor = encontrados.get(j);
                        System.out.println((j + 1) + ". " + actor.actor
                                + " | PageRank: " + (actor.pageRank * 100) + "%");
                    }
                }

                tiempoTotal += tiempo;
                System.out.println();
            }
            Utils.traza("tiempoMedio",
                    "Tiempo medio prueba (ms): " + (tiempoMedio / REPETICION_CADA_PRUEBA));
        }
        System.out.println("Pruebas PageRank/ordenacion: " + NUMERO_PRUEBAS);
        Utils.traza("tiempoPageRank",
                "Tiempo medio total (ms): " + (tiempoTotal / NUMERO_PRUEBAS));

        Utils.mostrarCronometro("programa", tiempoPrograma);
        Utils.traza("programa", "fin programa");

    }
}
