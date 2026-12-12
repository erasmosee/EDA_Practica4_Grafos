package eda.practica4;

public class Par implements Comparable<Par> {

    public String actor;
    public Double pageRank;

    public Par(String actor, Double pageRank) {
        this.actor = actor;
        this.pageRank = pageRank;
    }

    @Override
    public int compareTo(Par otro) {
        if (pageRank > otro.pageRank) {
            return -1;
        }
        if (pageRank < otro.pageRank) {
            return 1;
        }
        return actor.compareTo(otro.actor);
    }
}
