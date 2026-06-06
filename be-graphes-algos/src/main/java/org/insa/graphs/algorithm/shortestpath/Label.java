package org.insa.graphs.algorithm.shortestpath;

import org.insa.graphs.model.Arc;

public class Label implements Comparable<Label> {
    private int sommet;
    private boolean marque = false;
    private double coutReal;
    private Arc pere;

    public Label(int sommet, double coutReal, Arc pere) {
        this.sommet = sommet;
        this.coutReal = coutReal;
        this.pere = pere;
    }
    
    public int getSommet() {
        return this.sommet;
    }

    public boolean getMarque() {
        return this.marque;
    }

    public double getCost() {
        return this.coutReal;
    }

    public Arc getPere() {
        return this.pere;
    }

    public void setPere(Arc pere, double cout) {
        this.pere = pere;
        this.coutReal = cout;
    }

    public void setMarque() {
        this.marque = true;
    }

    @Override
    public int compareTo(Label lab) {
        return Double.compare(this.coutReal, lab.coutReal);
    }

}
