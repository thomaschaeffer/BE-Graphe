package org.insa.graphs.algorithm.shortestpath;

import org.insa.graphs.algorithm.AbstractInputData.Mode;
import org.insa.graphs.model.Arc;
import org.insa.graphs.model.Node;


public class AStarAlgorithm extends DijkstraAlgorithm {

    public AStarAlgorithm(ShortestPathData data) {
        super(data);
    }


    @Override
    public Label createLabel(Node node, Arc parent, double cost){
        final var destination = getInputData().getDestination();
        
        final var data = getInputData();

        double distance =  node.getPoint().distanceTo(destination.getPoint());

        if (data.getMode() == Mode.TIME) {
            int vitesseMax= data.getGraph().getGraphInformation().getMaximumSpeed();

            distance= distance/(vitesseMax/3.6);
        }

        return new LabelStar(node.getId(), cost, parent, distance);
    }

}

