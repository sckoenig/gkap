package gkap.aufgabe02;

import gkap.aufgabe01.GraphFormat;
import org.graphstream.algorithm.Prim;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.DefaultGraph;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class KruskalTest {

    private Graph testGraph;

    @BeforeEach
    void buildTestGraph() {
        testGraph = new MultiGraph("connectedSimple");
        testGraph.setStrict(false);
        testGraph.setAutoCreate(true);
        testGraph.addEdge("e1", "v1", "v3").addAttribute(GraphFormat.WEIGHT, 2);
        testGraph.addEdge("e2", "v4", "v6").addAttribute(GraphFormat.WEIGHT, 4);
        testGraph.addEdge("e3", "v1", "v2").addAttribute(GraphFormat.WEIGHT, 5);
        testGraph.addEdge("e4", "v1", "v4").addAttribute(GraphFormat.WEIGHT, 5);
        testGraph.addEdge("e5", "v4", "v5").addAttribute(GraphFormat.WEIGHT, 7);
        testGraph.addEdge("e6", "v5", "v1").addAttribute(GraphFormat.WEIGHT, 9);
        testGraph.addEdge("e7", "v6", "v3").addAttribute(GraphFormat.WEIGHT, 10);
        testGraph.addEdge("e8", "v3", "v2").addAttribute(GraphFormat.WEIGHT, 10);
        testGraph.addEdge("e9", "v4", "v3").addAttribute(GraphFormat.WEIGHT, 11);
    }

     /* Kruskal Tests:
       ÄK1:     directed Graph                  ->  Exception
       ÄK2:     no edge weights                 ->  Exception
       ÄK3:     undirected Graph with weights   ->  MSF and Weight
     */

    /**
     * ÄK1 : directed Graph
     * expected Behaviour: Throw Exception
     */
    @Test
    void calculatedMinimumSpanningForestDirecedGraphFail() {
        Graph directedFailGraph = new SingleGraph("directedFailGraph");
        directedFailGraph.setStrict(false);
        directedFailGraph.setAutoCreate(true);

        directedFailGraph.addEdge("AB", "A", "B", true);
        assertThrows(IllegalArgumentException.class, () -> new Kruskal(directedFailGraph));
    }

    /**
     * ÄK2: Graph with no edge weights
     * Expected behaviour: throws an IllegalArgument Exception
     */
    @Test
    void initializeKruskalFailInputGraphNoEdgeWeights() {
        Graph testGraphNegativeEdgeWeights = new DefaultGraph("testGraphNegativeEdgeWeights");
        testGraphNegativeEdgeWeights.addNode("v1");
        testGraphNegativeEdgeWeights.addNode("v2");
        testGraphNegativeEdgeWeights.addNode("v3");
        testGraphNegativeEdgeWeights.addEdge("e1", "v1", "v2");
        testGraphNegativeEdgeWeights.addEdge("e2", "v2", "v3").addAttribute("weight", 15);

        assertThrows(IllegalArgumentException.class, () -> new Kruskal(testGraphNegativeEdgeWeights));
    }

    /**
     * ÄK3: undirected graph with positive edge weights.
     * Expected Behavior: MSF as List of edges and correct weight.
     */
    @Test
    void calculateMinimumSpanningForestSuccessConnectedSimpleGraph() {
        kruskalGsKruskalCompare(testGraph, true);
    }

    /**
     * ÄK3: undirected graph with positive edge weights.
     * Expected Behavior: MSF as List of edges and correct weight.
     */
    @Test
    void calculateMinimumSpanningForestSuccessConnectedMultiGraph() {
        testGraph.addEdge("e10", "v1", "v1").addAttribute(GraphFormat.WEIGHT, 2);
        testGraph.addEdge("e11", "v1", "v2").addAttribute(GraphFormat.WEIGHT, 6);
        testGraph.addEdge("e12", "v1", "v3").addAttribute(GraphFormat.WEIGHT, 3);
        testGraph.addEdge("e13", "v3", "v3").addAttribute(GraphFormat.WEIGHT, 2);
        testGraph.addEdge("e14", "v5", "v4").addAttribute(GraphFormat.WEIGHT, 8);

        kruskalGsKruskalCompare(testGraph, true);
    }

    /**
     * ÄK3: undirected graph with positive edge weights.
     * Expected Behavior: MSF as List of edges and correct weight.
     */
    @Test
    void calculateMinimumSpanningForestSuccessUnconnectedGraph() {
        testGraph.addEdge("e10", "v7", "v8").addAttribute(GraphFormat.WEIGHT, 2);
        testGraph.addEdge("e11", "v7", "v9").addAttribute(GraphFormat.WEIGHT, 3);
        testGraph.addEdge("e12", "v7", "v9").addAttribute(GraphFormat.WEIGHT, 1);
        testGraph.addEdge("e13", "v8", "v9").addAttribute(GraphFormat.WEIGHT, 1);

        kruskalGsKruskalCompare(testGraph, true);
    }



    /* Randomized Tests */

    private final Random random = new Random();
    private final int nodeCount1 = 10000;
    private final int nodeCount2 = 500000;
    private final int nodeCount3 = random.nextInt(1, 500000);

    private final int edgeCount1 = 20000;
    private final int edgeCount2 = 700000;

    @Test
    void compareKruskalPrimOnRandomizedConnectedGraph() {
        int edgeCount3 = random.nextInt(nodeCount3 - 1, 500001);
        Graph graph1 = GraphGenerator.createRandomConnectedGraph("1", nodeCount1, edgeCount1);
        Graph graph2 = GraphGenerator.createRandomConnectedGraph("2", nodeCount2, edgeCount2);
        Graph graph3 = GraphGenerator.createRandomConnectedGraph("3", nodeCount3, edgeCount3);
        kruskalPrimCompare(graph1);
        kruskalPrimCompare(graph2);
        kruskalPrimCompare(graph3);
    }

    /**
     * Compares GraphStreams Prim and our Kruskal on a randomized graph
     */
    @Test
    void compareKruskalPrimOnRandomizedGraph() {
        int edgeCount3 = random.nextInt(0, 500000);
        Graph graph1 = GraphGenerator.createRandomGraph("1", nodeCount1, edgeCount1);
        Graph graph2 = GraphGenerator.createRandomGraph("2", nodeCount2, edgeCount2);
        Graph graph3 = GraphGenerator.createRandomGraph("3", nodeCount3, edgeCount3);

        kruskalPrimCompare(graph1);
        kruskalPrimCompare(graph2);
        kruskalPrimCompare(graph3);
    }

    /**
     * Compares our Kruskal implementation against graphstream's Prim Implementation by
     * comparing the weight and edgecount of the resulting minimum spanning forests.
     *
     * @param graph graph to compare on
     */
    private void kruskalPrimCompare(Graph graph) {
        Kruskal kruskal = new Kruskal(graph);
        List<Edge> msf = kruskal.findMinimumSpanningForest();
        int weight = kruskal.getWeight();

        Prim prim = new Prim("ui.class", "intree", "notintree");
        prim.init(graph);
        prim.compute();
        Iterable<Edge> gsMsf = prim.getTreeEdges();
        double gsWeight = prim.getTreeWeight();

        int count = 0;
        for (Edge ignored : gsMsf) {
            count++;
        }
        assertEquals(count, msf.size());
        assertEquals((int) gsWeight, weight);
    }

    /**
     * Compares Kruskal results with GraphStream implementation by comparing the weight and edgecount of the
     * resulting minimum spanning forests.
     * Checks for equal edges, if onlyOneMsfPossible is set to true.
     *
     * @param graph              graph to test on
     * @param onlyOneMsfPossible if the given graph contains only one possible minimum spanning forest
     */
    private void kruskalGsKruskalCompare(Graph graph, boolean onlyOneMsfPossible) {
        Kruskal kruskal = new Kruskal(graph);
        List<Edge> msf = kruskal.findMinimumSpanningForest();
        int weight = kruskal.getWeight();

        org.graphstream.algorithm.Kruskal gsKruskal = new org.graphstream.algorithm.Kruskal("ui.class", "intree", "notintree");
        gsKruskal.init(graph);
        gsKruskal.compute();
        Iterable<Edge> gsMsf = gsKruskal.getTreeEdges();
        double gsWeight = gsKruskal.getTreeWeight();

        Edge edge;
        int count = 0;
        for (Edge value : gsMsf) {
            edge = value;
            count++;
            if (onlyOneMsfPossible && !msf.contains(edge)) fail();
        }

        assertEquals(count, msf.size());
        assertEquals((int) gsWeight, weight);
    }

}
