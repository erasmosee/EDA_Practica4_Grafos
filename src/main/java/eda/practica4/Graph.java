package eda.practica4;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;

import eda.practica4.codigoAnterior.Actor;
import eda.practica4.codigoAnterior.OrderedDoubleLinkedList;
import eda.practica4.codigoAnterior.Pelicula;

/**
 * Grafo no dirigido de actores/actrices: dos actores estan unidos si han
 * participado juntos en alguna pelicula.
 */
public class Graph {

    static final double AMORTIGUACION_POR_DEFECTO = 0.85;
    static final double TOLERANCIA_POR_DEFECTO = 0.0001;

    // Nombre del actor -> identificador numerico.
    HashMap<String, Integer> th;
    // Identificador numerico -> nombre del actor.
    String[] keys;
    // Para cada identificador, los identificadores de los actores con los que
    // ha compartido alguna pelicula (sin repetidos).
    ArrayList<Integer>[] adjList;
    // Numero de iteraciones que necesito la ultima llamada a pageRank().
    int iteraciones;

    public Graph() {
        th = new HashMap<>();
        keys = new String[0];
        adjList = new ArrayList[0];
    }

    /**
     * <b>O(sum(k_p^2))</b> en media: k_p actores de la pelicula p. Evitar
     * repetidos cuesta O(1) gracias a un HashSet por actor.
     *
     * Pre: peliculas no es null y cada pelicula tiene su lista de actores.
     * Post: th, keys y adjList describen el grafo; adjList[i] no tiene
     * repetidos ni contiene a i, y la relacion es simetrica.
     *
     * @param peliculas peliculas de las que se extraen las relaciones
     */
    public void crearGrafo(OrderedDoubleLinkedList<Pelicula> peliculas) {
        crearGrafo(peliculas, Integer.MAX_VALUE);
    }

    /**
     * Crea el grafo usando como maximo los primeros actores encontrados.
     * Las relaciones solo se conservan entre los actores seleccionados.
     *
     * @param peliculas peliculas de las que se extraen las relaciones
     * @param maxActores numero maximo de actores del grafo
     * @throws IllegalArgumentException si maxActores es negativo
     */
    public void crearGrafo(OrderedDoubleLinkedList<Pelicula> peliculas, int maxActores) {
        if (maxActores < 0) {
            throw new IllegalArgumentException("El numero maximo de actores no puede ser negativo.");
        }

        // Paso 1: llenar “th”
        // Si sale en mas peliculas no le damos otro numero.
        th = new HashMap<>();

        // Recorremos todo n*m por cada pelicula todos los actores
        for (Pelicula pelicula : peliculas) {
            for (Actor actor : pelicula.getActorLinkedList()) {
                String nombreActor = actor.getName();

                if (!th.containsKey(nombreActor) && th.size() < maxActores) {
                    // El numero nuevo es la cantidad de actores que ya tenemos.
                    th.put(nombreActor, th.size());
                }
            }
        }

        // Paso 2: llenar “keys”
        keys = new String[th.size()];
        for (String k : th.keySet()) {
            keys[th.get(k)] = k;
        }

        // Paso 3: un HashSet de vecinos por actor. Comprobar si un vecino ya
        // esta es O(1) en media (con ArrayList.contains seria O(grado)).
        HashSet<Integer>[] vecinos = new HashSet[th.size()];
        for (int i = 0; i < vecinos.length; i++) {
            vecinos[i] = new HashSet<>();
        }

        // Ahora conectamos a los actores que salen en la misma pelicula.
        for (Pelicula pelicula : peliculas) {
            for (Actor actorA : pelicula.getActorLinkedList()) {
                // Guardamos el numero de este actor.
                Integer a = th.get(actorA.getName());
                if (a == null) {
                    continue;
                }

                for (Actor actorB : pelicula.getActorLinkedList()) {
                    // Lo comparamos con los otros actores de la pelicula.
                    Integer b = th.get(actorB.getName());

                    // Solo una vez por pareja (a < b); el HashSet evita repetidos
                    // si coinciden en mas de una pelicula.
                    if (b != null && a.intValue() < b.intValue()) {
                        vecinos[a].add(b);
                        vecinos[b].add(a);
                    }
                }
            }
        }

        // Paso 4: pasamos los vecinos a "adjList", que se recorre mas rapido.
        adjList = new ArrayList[th.size()];
        for (int i = 0; i < adjList.length; i++) {
            adjList[i] = new ArrayList<>(vecinos[i]);
        }
    }

    /**
     * <b>O(V)</b>: numero de aristas del grafo. Como no es dirigido, cada
     * arista aparece en la lista de sus dos extremos.
     *
     * @return numero de aristas
     */
    public int numAristas() {
        int total = 0;
        for (ArrayList<Integer> lista : adjList) {
            total += lista.size();
        }
        return total / 2;
    }

    /**
     * <b>O(k(V + E))</b>: calcula la importancia de cada actor repartiendo
     * su valor entre sus vecinos hasta que los resultados apenas cambian.
     *
     * Si un actor no tiene vecinos, su importancia se reparte entre todos.
     *
     * @return importancia de cada actor, identificada por su nombre
     */
    public HashMap<String, Double> pageRank() {
        HashMap<String, Double> resultado = new HashMap<>();
        int cantidad = keys.length;
        iteraciones = 0;

        // Si no hay actores, no hay nada que calcular.
        if (cantidad == 0) {
            return resultado;
        }

        // Todos empiezan con la misma importancia.
        double[] actual = new double[cantidad];
        Arrays.fill(actual, 1.0 / cantidad);

        while (true) {
            iteraciones++;
            // Si un actor no tiene vecinos lo llaman sumidero.
            double sumideroSinEnlaces = 0.0;

            for (int origen = 0; origen < cantidad; origen++) {
                if (adjList[origen].isEmpty()) {
                    sumideroSinEnlaces += actual[origen];
                }
            }

            double[] siguiente = new double[cantidad];

            // Repartimos por igual la importancia de los actores sin vecinos
            // y la parte que no depende de los enlaces.
            double base = (1.0 - AMORTIGUACION_POR_DEFECTO) / cantidad
                    + AMORTIGUACION_POR_DEFECTO * sumideroSinEnlaces / cantidad;
            Arrays.fill(siguiente, base);

            // Cada actor reparte su importancia entre los actores vecinos.
            for (int origen = 0; origen < cantidad; origen++) {
                if (!adjList[origen].isEmpty()) {
                    double aporte = AMORTIGUACION_POR_DEFECTO * actual[origen]
                            / adjList[origen].size();

                    for (int destino : adjList[origen]) {
                        siguiente[destino] += aporte;
                    }
                }
            }

            // Comprobamos cuanto han cambiado los resultados en esta vuelta.
            double diferencia = 0.0;
            for (int i = 0; i < cantidad; i++) {
                diferencia += Math.abs(siguiente[i] - actual[i]);
            }

            actual = siguiente;
            // Paramos cuando los cambios son suficientemente pequeños.
            if (diferencia < TOLERANCIA_POR_DEFECTO) {
                break;
            }
        }

        // Guardamos la importancia de cada actor con su nombre.
        for (int i = 0; i < cantidad; i++) {
            resultado.put(keys[i], actual[i]);
        }

        return resultado;
    }

    /**
     * <b>O(k(V + E) + n log n)</b>: k iteraciones de pageRank y n actores
     * pedidos.
     *
     * Pre: el grafo esta creado y actores no es null.
     * Post: lista con los actores pedidos que estan en el grafo, ordenada de
     * mayor a menor PageRank (a igual PageRank, por nombre). Los actores que
     * no estan en el grafo se ignoran.
     *
     * @param actores nombres de los actores que se quieren ordenar
     * @return pares actor/PageRank ordenados de mayor a menor PageRank
     */
    public ArrayList<Par> buscarActores(ArrayList<String> actores) {
        HashMap<String, Double> ranking = pageRank();
        ArrayList<Par> resultado = new ArrayList<>();

        for (String nombre : actores) {
            Double valor = ranking.get(nombre);
            if (valor != null) {
                resultado.add(new Par(nombre, valor));
            }
        }

        Collections.sort(resultado);
        return resultado;
    }

    /**
     * <b>O(V + E)</b>: muestra cada actor con los actores con los que ha
     * compartido pelicula.
     */
    public void print() {
        // Mostramos cada actor y con quien esta conectado.
        for (int i = 0; i < adjList.length; i++) {
            System.out.print("Element: " + i + " " + keys[i] + " --> ");
            for (int k : adjList[i])
                System.out.print(keys[k] + " ### ");

            System.out.println();
        }
    }

    /**
     * <b>O(V + E)</b>: muestra el numero de relaciones que separan a nombre de
     * destino si es menor o igual que profundidad.
     *
     * Pre: el grafo esta creado.
     * Post: muestra la distancia (0 si son el mismo actor); si no se alcanza
     * con esa profundidad o algun actor no existe, lo indica.
     */
    public void print(String nombre, String destino, int profundidad) {
        Integer inicio = th.get(nombre);
        Integer fin = th.get(destino);

        if (inicio == null || fin == null) {
            System.out.println("No se encuentra el actor: " + (inicio == null ? nombre : destino));
            return;
        }
        if (profundidad < 0) {
            profundidad = 0;
        }

        boolean[] examinados = new boolean[th.size()];
        int[] distancia = new int[th.size()];
        Queue<Integer> porExaminar = new LinkedList<>();

        examinados[inicio] = true;
        porExaminar.add(inicio);

        while (!porExaminar.isEmpty()) {
            int actual = porExaminar.remove();
            if (actual == fin) {
                System.out.println(nombre + " esta a una distancia " + distancia[actual] + " de " + destino);
                return;
            }
            if (distancia[actual] < profundidad) {
                for (int vecino : adjList[actual]) {
                    if (!examinados[vecino]) {
                        examinados[vecino] = true;
                        distancia[vecino] = distancia[actual] + 1;
                        porExaminar.add(vecino);
                    }
                }
            }
        }
        System.out.println(nombre + " no esta a una distancia <= " + profundidad + " de " + destino);
    }

    /**
     * <b>O(1)</b> en media: identificador numerico de un actor.
     *
     * @throws IllegalArgumentException si el actor no esta en el grafo
     */
    private int identificador(String nombre) {
        Integer id = th.get(nombre);
        if (id == null) {
            throw new IllegalArgumentException("No se encuentra el actor: " + nombre);
        }
        return id;
    }

    /**
     * <b>O(V + E)</b> (parte opcional): recorrido en anchura que devuelve la
     * cadena de relaciones entre a1 y a2.
     *
     * Pre: el grafo esta creado.
     * Post: lista a1, ..., a2 de longitud minima en la que cada par consecutivo
     * ha compartido pelicula; vacia si no hay conexion; un solo elemento si
     * a1 es a2.
     *
     * @throws IllegalArgumentException si algun actor no esta en el grafo
     */
    public ArrayList<String> estanConectados(String a1, String a2) {
        // Usamos una cola para ir revisando los actores pendientes.
        Queue<Integer> porExaminar = new LinkedList<>();
        int[] padre = new int[th.size()];
        // Buscamos los numeros que tienen los dos actores.
        int pos1 = identificador(a1);
        int pos2 = identificador(a2);
        ArrayList<String> camino = new ArrayList<>();
        boolean enc;
        // Aqui marcamos los actores que ya hemos revisado.
        boolean[] examinados = new boolean[th.size()];

        // Si es el mismo actor, ya sabemos que estan conectados.
        enc = pos1 == pos2;
        // Empezamos por el primer actor.
        examinados[pos1] = true;
        porExaminar.add(pos1);

        // Seguimos mientras queden actores en la cola y no encontremos al otro.
        while (!porExaminar.isEmpty() && !enc) {
            int actual = porExaminar.remove();

            // Miramos con que actores ha compartido pelicula este.
            for (int vecino : adjList[actual]) {
                if (vecino == pos2) {
                    enc = true;
                    padre[vecino] = actual;
                    break;
                }

                if (!examinados[vecino]) {
                    // Lo marcamos para no volver a revisarlo y lo ponemos en la cola.
                    examinados[vecino] = true;
                    porExaminar.add(vecino);
                    padre[vecino] = actual;
                }
            }
        }
        if (enc) {
            // Reconstruimos el camino desde el destino siguiendo padre.
            int paso = pos2;
            camino.add(keys[paso]);
            while (paso != pos1) {
                paso = padre[paso];
                camino.add(keys[paso]);
            }
            Collections.reverse(camino);
        }
        return camino;

    }

    /**
     * <b>O(V + E)</b>: recorrido en anchura que indica si hay una cadena de
     * relaciones entre a1 y a2.
     *
     * Pre: el grafo esta creado.
     * Post: true si y solo si hay camino; un actor esta conectado consigo
     * mismo.
     *
     * @throws IllegalArgumentException si algun actor no esta en el grafo
     */
    public boolean estanConectadosBoolean(String a1, String a2) {
        // Usamos una cola para ir revisando los actores pendientes.
        Queue<Integer> porExaminar = new LinkedList<>();

        // Buscamos los numeros que tienen los dos actores.
        int pos1 = identificador(a1);
        int pos2 = identificador(a2);
        boolean enc;
        // Aqui marcamos los actores que ya hemos revisado.
        boolean[] examinados = new boolean[th.size()];

        // Si es el mismo actor, ya sabemos que estan conectados.
        enc = pos1 == pos2;
        // Empezamos por el primer actor.
        examinados[pos1] = true;
        porExaminar.add(pos1);

        // Seguimos mientras queden actores en la cola y no encontremos al otro.
        while (!porExaminar.isEmpty() && !enc) {
            int actual = porExaminar.remove();

            // Miramos con que actores ha compartido pelicula este.
            for (int vecino : adjList[actual]) {
                if (vecino == pos2) {
                    enc = true;
                    break;
                }

                if (!examinados[vecino]) {
                    // Lo marcamos para no volver a revisarlo y lo ponemos en la cola.
                    examinados[vecino] = true;
                    porExaminar.add(vecino);
                }
            }
        }

        // Devolvemos si hemos encontrado un camino entre los dos.
        return enc;

    }
}
