package eda.practica4;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import eda.practica4.codigoAnterior.Actor;
import eda.practica4.codigoAnterior.OrderedDoubleLinkedList;
import eda.practica4.codigoAnterior.Pelicula;

/**
 * Prueba de correccion con un grafo pequeno hecho a mano:
 * P1 = {A, B, C}, P2 = {C, D}, P3 = {E}.
 * Aristas: A-B, A-C, B-C, C-D. E no tiene vecinos (sumidero).
 */
public class PruebaCorreccion {

    private static final double EPSILON = 1e-9;
    private static int fallos = 0;

    public static void main(String[] args) {
        OrderedDoubleLinkedList<Pelicula> peliculas = new OrderedDoubleLinkedList<>();
        peliculas.add(pelicula("p1", "Pelicula 1", "A", "B", "C"));
        peliculas.add(pelicula("p2", "Pelicula 2", "C", "D"));
        peliculas.add(pelicula("p3", "Pelicula 3", "E"));

        Graph grafo = new Graph();
        grafo.crearGrafo(peliculas);
        grafo.print();
        System.out.println();

        comprobar(grafo.keys.length == 5, "el grafo tiene 5 actores");
        comprobar(grafo.numAristas() == 4, "el grafo tiene 4 aristas");

        HashMap<String, Double> pr = grafo.pageRank();
        System.out.println("Iteraciones hasta converger: " + grafo.iteraciones);

        double suma = 0.0;
        for (double valor : pr.values()) {
            suma += valor;
        }
        comprobar(Math.abs(suma - 1.0) < 1e-6, "la suma de los PageRank es 1 (" + suma + ")");
        comprobar(Math.abs(pr.get("A") - pr.get("B")) < EPSILON, "A y B tienen el mismo PageRank");
        for (String otro : new String[] { "A", "B", "D", "E" }) {
            comprobar(pr.get("C") > pr.get(otro), "C tiene mas PageRank que " + otro);
        }

        ArrayList<Par> ranking = grafo.buscarActores(
                new ArrayList<>(Arrays.asList("E", "D", "C", "B", "A", "NoExiste")));
        System.out.println();
        System.out.println("buscarActores:");
        for (Par par : ranking) {
            System.out.printf("  < %s, %.4f >%n", par.actor, par.pageRank);
        }
        comprobar(ranking.size() == 5, "buscarActores ignora a los actores que no estan");
        boolean ordenado = true;
        for (int i = 1; i < ranking.size(); i++) {
            if (ranking.get(i - 1).pageRank < ranking.get(i).pageRank) {
                ordenado = false;
            }
        }
        comprobar(ordenado, "buscarActores devuelve de mayor a menor PageRank");
        comprobar(ranking.get(0).actor.equals("C"), "el primero es C");

        System.out.println();
        System.out.println(fallos == 0 ? "Todas las comprobaciones son correctas."
                : fallos + " comprobacion(es) han fallado.");
    }

    private static Pelicula pelicula(String id, String nombre, String... actores) {
        Pelicula p = new Pelicula(id, nombre, 2000);
        for (String a : actores) {
            p.getActorLinkedList().addToRear(new Actor(a, a, 2000));
        }
        return p;
    }

    private static void comprobar(boolean condicion, String descripcion) {
        System.out.println((condicion ? "[OK]    " : "[FALLO] ") + descripcion);
        if (!condicion) {
            fallos++;
        }
    }
}
