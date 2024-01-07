package gkap.aufgabe03;

import gkap.aufgabe01.GraphFormat;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class HierholzerTest {

    /*
     * 1: Hierholzer
     * ÄK1: not connected       -> Exception
     * ÄK2: directed            -> Exception
     * ÄK3: node degrees uneven -> Exception
     * ÄK4: eulerian graph      -> tour
     */

    /**
     * ÄK1: not connected -> Exception
     */
    @Test
    void getEulerianTourFailNotConnected() {
        Graph graph = new MultiGraph("unconnected");
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "v1", "v2");
        graph.addEdge("e2", "v1", "v3");
        graph.addEdge("e3", "v2", "v3");
        graph.addEdge("e4", "v1", "v2");
        graph.addEdge("e5", "v4", "v5");
        graph.addEdge("e6", "v5", "v4");

        assertThrows(IllegalArgumentException.class, () -> new Hierholzer(graph));
    }

    /**
     * ÄK2: directed graph input -> Exception
     */
    @Test
    void getEulerianTourFailDirectedGraph() {
        Graph graph = new MultiGraph("directed");
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "v1", "v2", true);
        graph.addEdge("e2", "v1", "v3", false);

        assertThrows(IllegalArgumentException.class, () -> new Hierholzer(graph));
    }

    /**
     * ÄK3: node degrees uneven -> Exception
     */
    @Test
    void getEulerianTourFailUnevenNodeDegrees() {
        Graph graph = new MultiGraph("uneven");
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "v1", "v2");
        graph.addEdge("e2", "v1", "v3");
        graph.addEdge("e3", "v2", "v3");
        graph.addEdge("e4", "v1", "v2");
        graph.addEdge("e5", "v1", "v3");

        assertThrows(IllegalArgumentException.class, () -> new Hierholzer(graph));
    }

    /**
     * ÄK4.1 eulerian multigraph -> tour
     */
    @Test
    void getEulerianTourSuccessMultigraph() {
        Graph graph = new MultiGraph("successTour");
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "v1", "v2");
        graph.addEdge("e2", "v1", "v4");
        graph.addEdge("e3", "v2", "v5");
        graph.addEdge("e4", "v4", "v6");
        graph.addEdge("e5", "v2", "v5");
        graph.addEdge("e6", "v3", "v6");
        graph.addEdge("e7", "v3", "v4");
        graph.addEdge("e8", "v3", "v5");
        graph.addEdge("e9", "v4", "v5");
        graph.addEdge("e10", "v2", "v3");

        assertTrue(EulerUtils.isEulerianGraph(graph));

        Hierholzer hierholzer = new Hierholzer(graph);
        Tour hierholzerTour = hierholzer.getEulerianTour();

        assertTrue(EulerUtils.isEulerianTour(graph, hierholzerTour));
    }

    /**
     * ÄK4.2 eulerian simple graph -> tour
     */
    @Test
    void getEulerianTourSuccessSimpleGraph() throws IOException {
        Graph g1 = GraphFormat.readFromFile("src/main/resources/EulerGraphen/eulG1.grph", true);
        assertTrue(EulerUtils.isEulerianGraph(g1));

        Hierholzer hierholzer = new Hierholzer(g1);
        Tour hierholzerTour = hierholzer.getEulerianTour();
        assertTrue(EulerUtils.isEulerianTour(g1, hierholzerTour));
    }

    /**
     * ÄK4 eulG1.grph graph -> tour
     */
    @Test
    void getEulerianTourSuccessEulG1() throws IOException {
        Graph g1 = GraphFormat.readFromFile("src/main/resources/EulerGraphen/eulG1.grph", false);
        assertTrue(EulerUtils.isEulerianGraph(g1));

        Hierholzer hierholzer = new Hierholzer(g1);
        Tour hierholzerTour = hierholzer.getEulerianTour();
        assertTrue(EulerUtils.isEulerianTour(g1, hierholzerTour));
    }

    /**
     * ÄK4 eulG2.grph graph -> tour
     */
    @Test
    void getEulerianTourSuccessEulG2() throws IOException {
        Graph g2 = GraphFormat.readFromFile("src/main/resources/EulerGraphen/eulG2.grph", false);
        assertTrue(EulerUtils.isEulerianGraph(g2));

        Hierholzer hierholzer = new Hierholzer(g2);
        Tour hierholzerTour = hierholzer.getEulerianTour();
        assertTrue(EulerUtils.isEulerianTour(g2, hierholzerTour));
    }

    /**
     * ÄK4 eulG3.grph graph -> False, not connected
     */
    @Test
    void getEulerianTourFailEulG3() throws IOException {
        Graph g3 = GraphFormat.readFromFile("src/main/resources/EulerGraphen/eulG3.grph", true);
        assertFalse(EulerUtils.isEulerianGraph(g3));
    }

    @Test
    void getEulerianTourRandomGraph() {
        Random rand = new Random();
        int n1 = 10000;
        int m1 = 10000;
        int n2 = 50000;
        int m2 = 700000;
        int n3 = rand.nextInt(1, 50000);
        int m3 = rand.nextInt(n3, 700000);

        Graph g1 = EulerUtils.generateEulerianGraph("g1", n1, m1);
        Graph g2 = EulerUtils.generateEulerianGraph("g2", n2, m2);
        Graph g3 = EulerUtils.generateEulerianGraph("g3", n3, m3);

        assertTrue(EulerUtils.isEulerianTour(g1, new Hierholzer(g1).getEulerianTour()));
        assertTrue(EulerUtils.isEulerianTour(g2, new Hierholzer(g2).getEulerianTour()));
        assertTrue(EulerUtils.isEulerianTour(g3, new Hierholzer(g3).getEulerianTour()));
    }
}
