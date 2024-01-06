package gkap.aufgabe03;

import gkap.aufgabe01.GraphFormat;
import gkap.aufgabe01.GraphUtils;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.junit.jupiter.api.Test;


import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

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
    void getEulerianTourFailNotConnected(){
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
     * ÄK3: node degrees uneven -> Exception
     */
    @Test
    void getEulerianTourFailUnevenNodeDegrees(){
        Graph graph = new MultiGraph("unconnected");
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
     * ÄK4.1 eulerian graph -> tour
     */
    @Test
    void getEulerianTourSuccess() {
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

        int[] eulerianTestTour = new int[]{1, 10, 7, 4, 6, 8, 5, 3, 9, 2};
        Tour testTour = new Tour(graph.getNode("1"), arrayToEdgeList(graph, eulerianTestTour));

        assertEquals(hierholzerTour, testTour);
        assertTrue(EulerUtils.isEulerianTour(graph,hierholzerTour));
    }

    /**
     * ÄK4.2 eulG1.grph graph -> tour
     */
    @Test
    void getEulerianTourSuccessEulG1() throws IOException {
        Graph g1 = GraphFormat.readFromFile("src/main/resources/EulerGraphen/eulG1.grph", true);
        assertTrue(EulerUtils.isEulerianGraph(g1));

        Hierholzer hierholzer = new Hierholzer(g1);
        Tour hierholzerTour = hierholzer.getEulerianTour();
        assertTrue(EulerUtils.isEulerianTour(g1,hierholzerTour));
    }

    /**
     * ÄK4.3 eulG2.grph graph -> tour
     */
    @Test
    void getEulerianTourSuccessEulG2() throws IOException {
        Graph g2 = GraphFormat.readFromFile("src/main/resources/EulerGraphen/eulG2.grph", true);
        assertTrue(EulerUtils.isEulerianGraph(g2));

        Hierholzer hierholzer = new Hierholzer(g2);
        Tour hierholzerTour = hierholzer.getEulerianTour();
        assertTrue(EulerUtils.isEulerianTour(g2,hierholzerTour));
    }

    /**
     * ÄK4.3 eulG3.grph graph -> False, not connected
     */
    @Test
    void getEulerianTourFailEulG3() throws IOException {
        Graph g3 = GraphFormat.readFromFile("src/main/resources/EulerGraphen/eulG3.grph", true);
        assertFalse(EulerUtils.isEulerianGraph(g3));
    }

    private List<Edge> arrayToEdgeList(Graph graph, int[] array) {
        return Arrays.stream(array).mapToObj(i -> (Edge) graph.getEdge(String.valueOf(i))).toList();
    }

}
