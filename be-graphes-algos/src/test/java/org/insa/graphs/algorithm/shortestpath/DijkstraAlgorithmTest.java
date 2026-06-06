package org.insa.graphs.algorithm.shortestpath;

// import java.io.BufferedInputStream;
// import java.io.DataInputStream;
// import java.io.FileInputStream;
// import java.nio.file.Path;

import org.insa.graphs.algorithm.AbstractInputData.Mode;
// import org.insa.graphs.algorithm.ArcInspector;
import org.insa.graphs.model.Arc;
// import org.insa.graphs.model.Graph;
// import org.insa.graphs.model.GraphStatistics;
// import org.insa.graphs.model.io.BinaryGraphReader;
// import org.insa.graphs.model.io.BinaryPathReader;
// import org.insa.graphs.model.io.GraphReader;
// import org.insa.graphs.model.io.PathReader;

import java.io.IOException;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import org.insa.graphs.algorithm.AbstractSolution;
import org.insa.graphs.algorithm.ArcInspector;
import org.insa.graphs.algorithm.shortestpath.DijkstraAlgorithm;
import org.insa.graphs.algorithm.shortestpath.ShortestPathAlgorithm;
import org.insa.graphs.algorithm.shortestpath.ShortestPathData;
import org.insa.graphs.algorithm.shortestpath.ShortestPathSolution;

import org.insa.graphs.model.Graph;
import org.insa.graphs.model.GraphStatistics;
import org.insa.graphs.model.Path;
import org.insa.graphs.model.io.BinaryGraphReader;
import org.insa.graphs.model.io.BinaryPathReader;
import org.insa.graphs.model.io.GraphReader;
import org.insa.graphs.model.io.PathReader;
import org.junit.Assert;
import org.junit.Test;

public class DijkstraAlgorithmTest {
    
    // @Test
    // public void testSimple1() {
    //     final var g = new Graph(null, null, null, null);
        
    // }

    @Test
    public void testCarre() throws Exception {

        final Graph graph;

        // create a graph reader
        try (final GraphReader reader = new BinaryGraphReader(new DataInputStream(
                new BufferedInputStream(getClass().getResourceAsStream("/maps/carre.mapgr"))))) {

            // read the graph
            graph = reader.read();
        }

        Assert.assertEquals(25, graph.size());

    } 

/////////////////////////////////////////////
    private Graph loadGraphe(String mapName) throws Exception{
        try (final GraphReader reader = new BinaryGraphReader(new DataInputStream(
            new BufferedInputStream(new FileInputStream(mapName))))) {

                return reader.read();
        }
    }

    private Path loadPath(Graph graph, String pathName) throws Exception{
        try (final PathReader pathReader = new BinaryPathReader(new DataInputStream(
            new BufferedInputStream(new FileInputStream(pathName))))) {

            // read the path
            return (Path) pathReader.readPath(graph);
        }
    }


    //TEST VERIFICATION DE CHEMIN
    private void checkReferencePath(String mapName, String pathName, Mode mode, int algorithm)throws Exception{
        Graph graph = loadGraphe(mapName);
        Path path=loadPath(graph, pathName);

        ShortestPathData data= new ShortestPathData(graph,path.getOrigin(),path.getDestination(), new ArcInspector() {
        @Override
        public boolean isAllowed(Arc arc) {
            return true;
        }

        @Override
        public double getCost(Arc arc) {
            if (mode == Mode.LENGTH){
                return arc.getLength();
            }
            return arc.getMinimumTravelTime();
        }

        @Override
        public int getMaximumSpeed() {
            return GraphStatistics.NO_MAXIMUM_SPEED;
        }

        @Override
        public Mode getMode() {
            return mode;
        }
        });
        
        DijkstraAlgorithm pathTest;
        if(algorithm==1){
            pathTest = new DijkstraAlgorithm (data);
        } else {
            pathTest = new AStarAlgorithm (data);
        }
        ShortestPathSolution pathResolve = pathTest.doRun();
        if (mode == Mode.LENGTH){
            Assert.assertEquals(pathResolve.getPath().getLength(), path.getLength(),1e-6);
        } else {
             Assert.assertEquals(pathResolve.getPath().getMinimumTravelTime(), path.getMinimumTravelTime(),1e-6); 
        }
    }
    //TEST CHEMIN NULL
        private void testPathNull(String mapName,int algorithm) throws Exception {
        Graph graph = loadGraphe(mapName);

        ShortestPathData data= new ShortestPathData(graph,graph.get(20),graph.get(20), new ArcInspector() {
        @Override
        public boolean isAllowed(Arc arc) {
            return true;
        }

        @Override
        public double getCost(Arc arc) {
            return arc.getLength();
        }

        @Override
        public int getMaximumSpeed() {
            return GraphStatistics.NO_MAXIMUM_SPEED;
        }

        @Override
        public Mode getMode() {
            return Mode.LENGTH;
        }
        });
        
        DijkstraAlgorithm pathTest;
        if(algorithm==1){
            pathTest = new DijkstraAlgorithm (data);
        } else {
            pathTest = new AStarAlgorithm (data);
        }
        ShortestPathSolution pathResolve = pathTest.doRun();

        Assert.assertEquals(pathResolve.getPath().getLength(), 0.0,1e-6);

    }

    //TEST CHEMIN IMPOSSIBLE
    private void testPathImpossible(String mapName,int algorithm) throws Exception {
        Graph graph = loadGraphe(mapName);

        ShortestPathData data= new ShortestPathData(graph,graph.get(5),graph.get(20), new ArcInspector() {
        @Override
        public boolean isAllowed(Arc arc) {
            return false;
        }

        @Override
        public double getCost(Arc arc) {
            return arc.getLength();
        }

        @Override
        public int getMaximumSpeed() {
            return GraphStatistics.NO_MAXIMUM_SPEED;
        }

        @Override
        public Mode getMode() {
            return Mode.LENGTH;
        }
        });
        
        DijkstraAlgorithm pathTest;
        if(algorithm==1){
            pathTest = new DijkstraAlgorithm (data);
        } else {
            pathTest = new AStarAlgorithm (data);
        }
        ShortestPathSolution pathResolve = pathTest.doRun();

        Assert.assertEquals(AbstractSolution.Status.INFEASIBLE, pathResolve.getStatus());
    }




    //TEST DIJKSTRA LENGTH PUIS TIME PUIS CHEMIN NULL ET ENFIN CHEMIN IMPOSSIBLE
    @Test
    public void testLength() throws Exception {
        checkReferencePath("/mnt/commetud/3eme Annee MIC/Graphes-et-Algorithmes/Maps/insa.mapgr","/mnt/commetud/3eme Annee MIC/Graphes-et-Algorithmes/Paths/path_fr31insa_rangueil_r2.path", Mode.LENGTH,1);
    }

    @Test
    public void testTime() throws Exception {
        checkReferencePath("/mnt/commetud/3eme Annee MIC/Graphes-et-Algorithmes/Maps/haute-garonne.mapgr","/mnt/commetud/3eme Annee MIC/Graphes-et-Algorithmes/Paths/path_fr31_insa_aeroport_time.path", Mode.TIME,1);
    }

    @Test
    public void testNull() throws Exception{
    testPathNull("/mnt/commetud/3eme Annee MIC/Graphes-et-Algorithmes/Maps/insa.mapgr", 1);
   } 

    @Test
    public void testImpossible() throws Exception{
    testPathImpossible("/mnt/commetud/3eme Annee MIC/Graphes-et-Algorithmes/Maps/insa.mapgr", 1);
   } 

      //TEST A* LENGTH PUIS TIME PUIS CHEMIN NULL PUIS CHEMIN IMPOSSIBLE
    @Test
    public void AtestLength() throws Exception {
        checkReferencePath("/mnt/commetud/3eme Annee MIC/Graphes-et-Algorithmes/Maps/insa.mapgr","/mnt/commetud/3eme Annee MIC/Graphes-et-Algorithmes/Paths/path_fr31insa_rangueil_r2.path", Mode.LENGTH,0);
    }

    @Test
    public void AtestTime() throws Exception {
        checkReferencePath("/mnt/commetud/3eme Annee MIC/Graphes-et-Algorithmes/Maps/haute-garonne.mapgr","/mnt/commetud/3eme Annee MIC/Graphes-et-Algorithmes/Paths/path_fr31_insa_aeroport_time.path", Mode.TIME,0);
    }

    @Test
    public void AtestNull() throws Exception{
    testPathNull("/mnt/commetud/3eme Annee MIC/Graphes-et-Algorithmes/Maps/insa.mapgr", 0);
   } 

    @Test
    public void AtestImpossible() throws Exception{
    testPathImpossible("/mnt/commetud/3eme Annee MIC/Graphes-et-Algorithmes/Maps/insa.mapgr", 0);
   } 

    private void testPath(String mapName,int algorithm) throws Exception {
        Graph graph = loadGraphe(mapName);

        ShortestPathData data= new ShortestPathData(graph,graph.get(20),graph.get(2000), new ArcInspector() {
        @Override
        public boolean isAllowed(Arc arc) {
            return true;
        }

        @Override
        public double getCost(Arc arc) {
            return arc.getLength();
        }

        @Override
        public int getMaximumSpeed() {
            return GraphStatistics.NO_MAXIMUM_SPEED;
        }

        @Override
        public Mode getMode() {
            return Mode.LENGTH;
        }
        });
        
        DijkstraAlgorithm pathTest;
        if(algorithm==1){
            pathTest = new DijkstraAlgorithm (data);
        } else {
            pathTest = new AStarAlgorithm (data);
        }

        long start = System.nanoTime();

        ShortestPathSolution pathResolve = pathTest.doRun();

        long end = System.nanoTime();
        System.out.println("Temps = " + (end - start)/1e6);
    }

    @Test
    public void testchrono() throws Exception {
        testPath("//INSERER GRAPHE",1);
    }
}

//              TLSE 20 -> 200  TLSE 20 -> 2000 TLSE 20 -> 20000   
//DIJKSTRA      25.2636ms       144.9638ms      179.9541ms         
//A*            23.8983ms       41.3859ms       81.0334ms                   


//              TLSE 20 -> 200  TLSE 20 -> 2000 TLSE 20 -> 20000   
//DIJKSTRA      9931            17041           32622              
//A*            1037            2460            6098                
