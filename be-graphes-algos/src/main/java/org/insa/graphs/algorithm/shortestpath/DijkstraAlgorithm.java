package org.insa.graphs.algorithm.shortestpath;

import java.util.ArrayList;
import java.util.Collections;

import org.insa.graphs.algorithm.AbstractSolution.Status;
import org.insa.graphs.algorithm.utils.BinaryHeap;
import org.insa.graphs.algorithm.utils.ElementNotFoundException;
import org.insa.graphs.model.Arc;
import org.insa.graphs.model.Graph;
import org.insa.graphs.model.Node;
import org.insa.graphs.model.Path;


public class DijkstraAlgorithm extends ShortestPathAlgorithm {

    public DijkstraAlgorithm(ShortestPathData data) {
        super(data);
    }

    public Label createLabel(Node id, Arc parent, double cost){
        return new Label(id.getId(), cost, parent);
    }

    @Override
    public ShortestPathSolution doRun() {



        // Retrieve the graph.
        ShortestPathData data = getInputData();
        Graph graph = data.getGraph();


        final int nbNodes = graph.size();

        // initialisation des lien label/Node
        Label[] correspondance = new Label[nbNodes];


        // for (Node i : graph.getNodes()) {
        //     correspondance[i.getId()] = CreateLabel(i);
        // }

        // TODO: implement the Dijkstra algorithm

        int origine = data.getOrigin().getId();
        correspondance[origine]= createLabel(data.getOrigin(), null, 0);

        // Notify observers about the first event (origin processed).
        notifyOriginProcessed(data.getOrigin());

        BinaryHeap<Label> tas = new BinaryHeap<>();
        tas.insert(correspondance[origine]);

        while (!tas.isEmpty()) {
            Label x = tas.findMin();
            tas.deleteMin();
            correspondance[x.getSommet()].setMarque(); // marque le sommet comme true
            notifyNodeMarked(graph.getNodes().get(x.getSommet()));          
            Node xNode = graph.getNodes().get(x.getSommet());

            if(xNode.equals( data.getDestination())){
                break;
            }

            for (Arc sucesseur : xNode.getSuccessors()) { // on parcourt tout les successeurs
                // Small test to check allowed roads...
                if (!data.isAllowed(sucesseur)) {
                    continue;
                }
                if(correspondance[sucesseur.getDestination().getId()]==null){
                    correspondance[sucesseur.getDestination().getId()] = createLabel(sucesseur.getDestination(),sucesseur,x.getCost() + data.getCost(sucesseur));
                    tas.insert(correspondance[sucesseur.getDestination().getId()]);
                }
                //implémenter le cout en fonction du temps (avec data)
                else if (!correspondance[sucesseur.getDestination().getId()].getMarque()) {
                    if (x.getCost() + data.getCost(sucesseur) < correspondance[sucesseur
                            .getDestination().getId()].getCost()) {
                        //inutile si on ignore si marqué + cumul dans le tas
                        // try {
                        //     tas.remove(correspondance[sucesseur.getDestination().getId()]);
                        // }
                        // catch (ElementNotFoundException e) { }
                        tas.remove(correspondance[sucesseur.getDestination().getId()]);
                        correspondance[sucesseur.getDestination().getId()].setPere(sucesseur,x.getCost() + data.getCost(sucesseur));
                        tas.insert(correspondance[sucesseur.getDestination().getId()]);
                    }
                }

            }
        }

        // on a fini l'algo maintenant on remonte le chemin

        // variable that will contain the solution of the shortest path problem
        ShortestPathSolution solution = null;
        // Destination has no predecessor, the solution is infeasible...
        if (correspondance[data.getDestination().getId()] == null) {
            solution = new ShortestPathSolution(data, Status.INFEASIBLE);
            System.out.print("null \n");

        }
        else {

            // The destination has been found, notify the observers.
            notifyDestinationReached(data.getDestination());

            // Create the path from the array of predecessors...
            ArrayList<Arc> arcs = new ArrayList<>();
            Arc arc = correspondance[data.getDestination().getId()].getPere();
            while (arc != null) {
                arcs.add(arc);
                arc = correspondance[arc.getOrigin().getId()].getPere();
            }

            // Reverse the path...
            Collections.reverse(arcs);

            // Create the final solution.
            solution = new ShortestPathSolution(data, Status.OPTIMAL,
                    new Path(graph, arcs));
        }
        // when the algorithm terminates, return the solution that has been found
        return solution;
    }

}
