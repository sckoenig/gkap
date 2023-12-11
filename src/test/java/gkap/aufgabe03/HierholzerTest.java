package gkap.aufgabe03;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.assertThrows;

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


}
