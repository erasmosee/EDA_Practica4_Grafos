package eda.practica4.codigoAnterior;

import java.util.ArrayList;

public final class Actor implements Comparable<Actor> {

    // atributos
    private String id;
    private String name;
    private final ArrayList<Integer> anios = new ArrayList<>();
    private UnorderedDoubleLinkedList<Pelicula> peliculaLinkedList = new UnorderedDoubleLinkedList<>();

    public Actor(String sId, String sName, int iAnio) { // Constructora
        id = sId;
        name = sName;
        addAnio(iAnio);

    }

    public String getId() {
        return id;
    }

    public void setId(String sId) {
        this.id = sId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void addAnio(int anio) {
        if (!anios.contains(anio)) {
            anios.add(anio);
        }
    }

    public ArrayList<Integer> getAnios() {
        return new ArrayList<>(anios);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        Actor other = (Actor) obj;
        if (id == null) {
            if (other.id != null) {
                return false;
            }
        } else if (!id.equals(other.id)) {
            return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        if (id == null) {
            return 0;
        }
        return id.hashCode();
    }

    @Override
    public int compareTo(Actor arg0) {
        // return name.compareToIgnoreCase(arg0.name);
        Utils.incrementarContadorcomparaciones();
        return id.compareTo(arg0.id);
    }

    @Override
    public String toString() {
        return name + " " + id;
    }

    public UnorderedDoubleLinkedList<Pelicula> getPeliculaLinkedList() {
        return peliculaLinkedList;
    }

    public void setPeliculaLinkedList(UnorderedDoubleLinkedList<Pelicula> peliculaLinkedList) {
        this.peliculaLinkedList = peliculaLinkedList;
    }

    /**
     * <b>O(n(m + n + k))</b>: combina las películas de {@code otro} con las de
     * este actor. {@code n} es el número de películas de {@code otro},
     * {@code m} el número inicial de películas de este actor y {@code k} el
     * máximo de actores asociados a una película.
     *
     * @param otro actor cuyas películas se incorporan a este actor
     */
    public void combinarCon(Actor otro) {

        for (Pelicula pelicula : otro.getPeliculaLinkedList()) {
            Pelicula peliculaDelActor = peliculaLinkedList.findOrAdd(pelicula);
            peliculaDelActor.getActorLinkedList().findOrAdd(this);
        }
    }

    public static Actor buscarPorId(OrderedDoubleLinkedList<Actor> actores, String id) {
        for (Actor actor : actores) {
            if (actor.getId().equals(id)) {
                return actor;
            }
        }
        return null;
    }

    public static Actor buscarPorNombre(OrderedDoubleLinkedList<Actor> actores, String nombre) {
        for (Actor actor : actores) {
            if (actor.getName().equals(nombre)) {
                return actor;
            }
        }
        return null;
    }

} // end Actor
