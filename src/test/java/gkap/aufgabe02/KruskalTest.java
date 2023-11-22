package gkap.aufgabe02;

import gkap.aufgabe01.GraphFormat;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KruskalTest {

    private Graph getTestGraph(){
        Graph graph = new MultiGraph("connectedSimple");
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "v1", "v3").addAttribute(GraphFormat.WEIGHT, 2);
        graph.addEdge("e2", "v4", "v6").addAttribute(GraphFormat.WEIGHT, 4);
        graph.addEdge("e3", "v1", "v2").addAttribute(GraphFormat.WEIGHT, 5);
        graph.addEdge("e4", "v1", "v4").addAttribute(GraphFormat.WEIGHT, 5);
        graph.addEdge("e5", "v4", "v5").addAttribute(GraphFormat.WEIGHT, 7);
        graph.addEdge("e6", "v5", "v1").addAttribute(GraphFormat.WEIGHT, 9);
        graph.addEdge("e7", "v6", "v3").addAttribute(GraphFormat.WEIGHT, 10);
        graph.addEdge("e8", "v3", "v2").addAttribute(GraphFormat.WEIGHT, 10);
        graph.addEdge("e9", "v4", "v3").addAttribute(GraphFormat.WEIGHT, 11);

        return graph;
    }

    /* 3: Kruskal Tests */

    /**
     * ÄK3: undirected graph with positive edge weights.
     * Expected Behavior: MSF as List of edges and correct weight.
     */
    @Test
    void calculateMinimumSpanningForestSuccessConnectedSimpleGraph() {
        int expectedEdgeCount = 5;
        int expectedWeight = 23;

        Graph graph = getTestGraph();

        Kruskal kruskal = new Kruskal(graph);
        List<Edge> msf = kruskal.findMinimumSpanningForest();
        int weight = kruskal.getWeight();

        org.graphstream.algorithm.Kruskal gsKruskal = new org.graphstream.algorithm.Kruskal("ui.class", "intree", "notintree");
        gsKruskal.init(graph);
        gsKruskal.compute();
        Iterable<Edge> gsMsf = gsKruskal.getTreeEdges();
        double gsWeight = gsKruskal.getTreeWeight();

        assertEquals(expectedEdgeCount, msf.size());
        assertEquals((int) gsWeight, weight);
        assertEquals(expectedWeight, weight);
        gsMsf.forEach((edge) -> {
            if (!msf.contains(edge)) fail();
        });
    }

    /**
     * ÄK3: undirected graph with positive edge weights.
     * Expected Behavior: MSF as List of edges and correct weight.
     */
    @Test
    void calculateMinimumSpanningForestSuccessConnectedMultiGraph() {
        int expectedEdgeCount = 5;
        int expectedWeight = 23;

        Graph graph = getTestGraph();
        graph.addEdge("e10", "v1", "v1").addAttribute(GraphFormat.WEIGHT, 2);
        graph.addEdge("e11", "v1", "v2").addAttribute(GraphFormat.WEIGHT, 6);
        graph.addEdge("e12", "v1", "v3").addAttribute(GraphFormat.WEIGHT, 3);
        graph.addEdge("e13", "v3", "v3").addAttribute(GraphFormat.WEIGHT, 2);
        graph.addEdge("e14", "v5", "v4").addAttribute(GraphFormat.WEIGHT, 8);

        Kruskal kruskal = new Kruskal(graph);
        List<Edge> msf = kruskal.findMinimumSpanningForest();
        int weight = kruskal.getWeight();

        org.graphstream.algorithm.Kruskal gsKruskal = new org.graphstream.algorithm.Kruskal("ui.class", "intree", "notintree");
        gsKruskal.init(graph);
        gsKruskal.compute();
        Iterable<Edge> gsMsf = gsKruskal.getTreeEdges();
        double gsWeight = gsKruskal.getTreeWeight();

        assertEquals(expectedEdgeCount, msf.size());
        assertEquals((int) gsWeight, weight);
        assertEquals(expectedWeight, weight);
        gsMsf.forEach((edge) -> {
            if (!msf.contains(edge)) fail();
        });
    }

    /**
     * ÄK3: undirected graph with positive edge weights.
     * Expected Behavior: MSF as List of edges and correct weight.
     */
    @Test
    void calculateMinimumSpanningForestSuccessUnconnectedGraph() {
        int expectedEdgeCount = 7;
        int expectedWeight = 25;

        Graph graph = getTestGraph();
        graph.addEdge("e10", "v7", "v8").addAttribute(GraphFormat.WEIGHT, 2);
        graph.addEdge("e11", "v7", "v9").addAttribute(GraphFormat.WEIGHT, 3);
        graph.addEdge("e12", "v7", "v9").addAttribute(GraphFormat.WEIGHT, 1);
        graph.addEdge("e13", "v8", "v9").addAttribute(GraphFormat.WEIGHT, 1);

        Kruskal kruskal = new Kruskal(graph);
        List<Edge> msf = kruskal.findMinimumSpanningForest();
        int weight = kruskal.getWeight();

        org.graphstream.algorithm.Kruskal gsKruskal = new org.graphstream.algorithm.Kruskal("ui.class", "intree", "notintree");
        gsKruskal.init(graph);
        gsKruskal.compute();
        Iterable<Edge> gsMsf = gsKruskal.getTreeEdges();
        double gsWeight = gsKruskal.getTreeWeight();

        assertEquals(expectedEdgeCount, msf.size());
        assertEquals((int) gsWeight, weight);
        assertEquals(expectedWeight, weight);
        gsMsf.forEach((edge) -> {
            if (!msf.contains(edge)) fail();
        });
    }

}
