package eda.practica4;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import org.junit.jupiter.api.Test;

import eda.practica4.codigoAnterior.Actor;
import eda.practica4.codigoAnterior.LectorPeliculasActores;
import eda.practica4.codigoAnterior.OrderedDoubleLinkedList;
import eda.practica4.codigoAnterior.Pelicula;
import eda.practica4.codigoAnterior.Utils;

/**
 * Pruebas de pageRank y buscarActores: grafos pequenos hechos a mano cuyo
 * resultado exacto se conoce, y el conjunto de datos completo.
 */
public class GraphTest {

    // pageRank para cuando la suma de diferencias es < 0.0001, asi que los
    // valores pueden diferir del valor exacto en algo menos que eso.
    private static final double TOL = 1e-3;

    // ---------------------------------------------------------------------
    // Utilidades para montar grafos a mano
    // ---------------------------------------------------------------------

    private static int contadorPeliculas = 0;

    private static Pelicula pelicula(String... actores) {
        contadorPeliculas++;
        Pelicula p = new Pelicula("p" + contadorPeliculas, "Pelicula " + contadorPeliculas, 2000);
        for (String a : actores) {
            p.getActorLinkedList().addToRear(new Actor(a, a, 2000));
        }
        return p;
    }

    private static Graph grafo(Pelicula... peliculas) {
        OrderedDoubleLinkedList<Pelicula> lista = new OrderedDoubleLinkedList<>();
        for (Pelicula p : peliculas) {
            lista.add(p);
        }
        Graph g = new Graph();
        g.crearGrafo(lista);
        return g;
    }

    private static ArrayList<String> lista(String... nombres) {
        return new ArrayList<>(Arrays.asList(nombres));
    }

    private static double suma(HashMap<String, Double> pr) {
        double s = 0.0;
        for (double v : pr.values()) {
            s += v;
        }
        return s;
    }

    // ---------------------------------------------------------------------
    // pageRank
    // ---------------------------------------------------------------------

    @Test
    void todosValenIgualEnUnGrafoCompleto() {
        HashMap<String, Double> pr = grafo(pelicula("A", "B", "C", "D")).pageRank();
        for (double v : pr.values()) {
            assertEquals(0.25, v, TOL);
        }
    }

    @Test
    void grafoEstrellaDaLosValoresCalculadosAMano() {
        // Centro C unido a tres actores que solo se relacionan con C.
        // Valores exactos resolviendo las ecuaciones de PageRank (d = 0.85):
        // PR(C) = 0.0375 + 0.85 * 3 * PR(H), PR(H) = 0.0375 + 0.85 * PR(C) / 3
        // => PR(C) = 0.133125 / 0.2775 = 0.4797, PR(H) = (1 - PR(C)) / 3 = 0.1734
        HashMap<String, Double> pr = grafo(pelicula("C", "H1"), pelicula("C", "H2"),
                pelicula("C", "H3")).pageRank();
        assertEquals(0.4797, pr.get("C"), TOL);
        assertEquals(0.1734, pr.get("H1"), TOL);
        assertEquals(0.1734, pr.get("H2"), TOL);
        assertEquals(0.1734, pr.get("H3"), TOL);
    }

    @Test
    void valoresSumanUnoConUnActorSinVecinos() {
        Graph g = grafo(pelicula("A", "B", "C"), pelicula("C", "D"), pelicula("E"));
        HashMap<String, Double> pr = g.pageRank();
        assertEquals(5, pr.size());
        assertEquals(1.0, suma(pr), 1e-6);
        assertEquals(pr.get("A"), pr.get("B"), 1e-9);
        for (String otro : new String[] { "A", "B", "D", "E" }) {
            assertTrue(pr.get("C") > pr.get(otro));
        }
        assertTrue(g.iteraciones > 0);
    }

    // ---------------------------------------------------------------------
    // buscarActores
    // ---------------------------------------------------------------------

    @Test
    void empateEnPageRankSeOrdenaPorNombre() {
        Graph g = grafo(pelicula("D", "B", "A", "C"));
        ArrayList<Par> r = g.buscarActores(lista("D", "C", "B", "A"));
        assertEquals("A", r.get(0).actor);
        assertEquals("B", r.get(1).actor);
        assertEquals("C", r.get(2).actor);
        assertEquals("D", r.get(3).actor);
    }

    // ---------------------------------------------------------------------
    // Datos completos (ruta de config.properties)
    // ---------------------------------------------------------------------

    @Test
    void compruebaPageRankConDatosCompletos() throws IOException {
        OrderedDoubleLinkedList<Actor> actores = new OrderedDoubleLinkedList<>();
        OrderedDoubleLinkedList<Pelicula> peliculas = new OrderedDoubleLinkedList<>();
        new LectorPeliculasActores().leerCarpeta(Utils.cargarPropiedad("datos.ruta"),
                actores, peliculas, 128);

        Graph g = new Graph();
        g.crearGrafo(peliculas);
        HashMap<String, Double> pr = g.pageRank();

        assertEquals(g.keys.length, pr.size());
        assertEquals(1.0, suma(pr), 1e-6);
        for (double v : pr.values()) {
            assertTrue(v > 0.0);
        }

        ArrayList<Par> r = g.buscarActores(lista("Karra Elejalde", "Charlize Theron",
                "Javier Bardem", "Penélope Cruz", "An So-yo"));
        assertEquals(5, r.size());
        for (int i = 1; i < r.size(); i++) {
            assertTrue(r.get(i - 1).pageRank >= r.get(i).pageRank);
        }
        for (Par p : r) {
            System.out.println(p.actor + " | PageRank: " + p.pageRank);
        }
    }
}
