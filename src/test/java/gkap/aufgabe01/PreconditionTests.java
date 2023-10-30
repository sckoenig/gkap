package gkap.aufgabe01;

import org.graphstream.graph.*;
import org.graphstream.graph.implementations.DefaultGraph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PreconditionTests {
    @Test
    public void PreconditionTestsLoop() {
        Graph testGraph = new DefaultGraph("Testgraph");
        testGraph.addNode("v1");
        testGraph.addNode("v2");
        testGraph.addEdge("e1","v1","v2");
        testGraph.addEdge("e2","v1","v1");

        Dijkstra testDji = new Dijkstra(testGraph,"v1");

        assertThrows(IllegalArgumentException.class, testDji::calculateShortestPaths);

        }

        @Test
        public void PreconditionTestsIsConnected() {
            Graph testGraph = new DefaultGraph("Testgraph");
            testGraph.addNode("v1");
            testGraph.addNode("v2");

            Dijkstra testDji = new Dijkstra(testGraph,"v1");

            assertThrows(IllegalArgumentException.class, testDji::calculateShortestPaths);

        }

    }



