package org.insa.graphs.algorithm.shortestpath;

import org.insa.graphs.model.Arc;

class LabelStar extends Label {
    private double costDestination;

    public LabelStar(int sommet, double coutReal, Arc pere, double costDestination) {
        super(sommet, coutReal, pere);
        this.costDestination = costDestination;
    }

    @Override
    public int compareTo(Label label) {
        final var thisTotalCost = getCost() + this.costDestination;
        final var otherTotalCost = label.getCost() + ((LabelStar)label).costDestination;

        final var compare = Double.compare(thisTotalCost, otherTotalCost);

        if (compare == 0) {
            return Double.compare(this.costDestination, ((LabelStar)label).costDestination);
        }

        return compare;
    }

}
