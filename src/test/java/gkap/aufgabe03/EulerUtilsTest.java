package gkap.aufgabe03;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.MultiGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EulerUtilsTest {

    private Graph singleEulerGraph;
    private Graph multiEulerGraph;

    @BeforeEach
    void setup() {
        this.singleEulerGraph = getSingleGraph();
        this.multiEulerGraph = getSingleGraph();
        this.multiEulerGraph.addEdge("10", "2", "6");
        this.multiEulerGraph.addEdge("11", "2", "3");
        this.multiEulerGraph.addEdge("12", "1", "1");
        this.multiEulerGraph.addEdge("13", "4", "4");
        this.multiEulerGraph.addEdge("14", "2", "6");
        this.multiEulerGraph.addEdge("15", "1", "2");
        this.multiEulerGraph.addEdge("16", "1", "3");
    }

    private Graph getSingleGraph() {
        Graph g = new MultiGraph("euler");
        g.setStrict(false);
        g.setAutoCreate(true);
        g.addEdge("1", "1", "2");
        g.addEdge("2", "2", "3");
        g.addEdge("3", "3", "4");
        g.addEdge("4", "4", "5");
        g.addEdge("5", "5", "6");
        g.addEdge("6", "6", "1");
        g.addEdge("7", "2", "6");
        g.addEdge("8", "2", "4");
        g.addEdge("9", "4", "6");

        return g;
    }

    /*
     * isEulerianGraph
     * ÄK1: invalid input           -> Exception
     * ÄK2: graph is eulerian       -> true
     * ÄK3: graph is not eulerian   -> false
     */

    /**
     * ÄK1: Invalid Input -> Exception
     */
    @Test
    void isEulerianGraphFail() {
        assertThrows(IllegalArgumentException.class, () -> EulerUtils.isEulerianGraph(null));
    }

    /**
     * ÄK2: graph is eulerian -> true
     */
    @Test
    void isEulerianGraphTrueWithLoop() {
        Graph g = new MultiGraph("withLoop");
        g.setStrict(false);
        g.setAutoCreate(true);
        g.addEdge("0", "4", "3");
        g.addEdge("1", "3", "1");
        g.addEdge("2", "1", "0");
        g.addEdge("3", "0", "2");
        g.addEdge("4", "2", "4");
        g.addEdge("5", "4", "4");

        assertTrue(EulerUtils.isEulerianGraph(g));
    }

    /**
     * ÄK2: graph is eulerian -> true
     */
    @Test
    void isEulerianGraphTrueWithMultiEdge() {
        Graph g = new MultiGraph("withMulti");
        g.setStrict(false);
        g.setAutoCreate(true);
        g.addEdge("1", "3", "1");
        g.addEdge("2", "1", "4");
        g.addEdge("3", "4", "0");
        g.addEdge("4", "0", "4");
        g.addEdge("5", "4", "2");
        g.addEdge("6", "2", "3");

        assertTrue(EulerUtils.isEulerianGraph(g));
    }

    /**
     * ÄK3: graph is not eulerian -> false
     */
    @Test
    void isEulerianGraphFalse() {
        Graph g = new MultiGraph("unevenDegree");
        g.setStrict(false);
        g.setAutoCreate(true);
        g.addEdge("1", "3", "1");
        g.addEdge("2", "1", "4");
        g.addEdge("3", "4", "0");
        g.addEdge("4", "0", "4");
        g.addEdge("5", "4", "2");
        g.addEdge("6", "2", "3");
        g.addEdge("7", "2", "3");

        assertFalse(EulerUtils.isEulerianGraph(g));
    }

    /*
     * generateEulerianGraph
     * ÄK1: nodes < 1       -> Exception
     * ÄK2: edges < nodes   -> Exception
     * ÄK3: name == null    -> Exception
     * ÄK4: valid input     -> eulerian graph
     */

    private void testGenerateEulerianGraph(int n, int m) {
        Graph g = EulerUtils.generateEulerianGraph("success", n, m);

        assertEquals(n, g.getNodeCount());
        assertEquals(m, g.getEdgeCount());
        assertTrue(EulerUtils.isEulerianGraph(g));
    }

    /**
     * ÄK1: nodes < 1, assertThrows IllegalArgumentException
     */
    @Test
    void generateEulerianGraphFailNodeCountBelowOne() {
        int nodeCount = -1;
        int edgeCount = 0;
        assertThrows(IllegalArgumentException.class, ()-> EulerUtils.generateEulerianGraph("failNodeCountBelowOne", nodeCount, edgeCount));
    }

    /**
     * ÄK2: edges < nodes, assertThrows IllegalArgumentException
     */
    @Test
    void generateEulerianGraphFailEdgeCountSmallerNodeCount() {
        int nodeCount = 200;
        int edgeCount = 199;
        assertThrows(IllegalArgumentException.class, ()-> EulerUtils.generateEulerianGraph("failEdgeCountSmallerNodeCount", nodeCount, edgeCount));
    }

    /**
     * ÄK3: name not valid, assertThrows IllegalArgumentException
     */
    @Test
    void generateEulerianGraphFailNoValidName() {
        String emptyName = "";
        String nullName = null;
        assertThrows(IllegalArgumentException.class, ()-> EulerUtils.generateEulerianGraph(emptyName, 15, 20));
        assertThrows(IllegalArgumentException.class, ()-> EulerUtils.generateEulerianGraph(nullName, 15, 20));
    }

    /**
     * ÄK4: valid input
     */
    @Test
    void generateEulerianGraphSuccess() {
        testGenerateEulerianGraph(30, 30);
        testGenerateEulerianGraph(40, 500);
        testGenerateEulerianGraph(40, 100000);
    }

    /*
     * isEulerianTour
     * ÄK1: input null      -> Exception
     * ÄK2: tour is not eulerian tour for graph -> false
     * ÄK3: tour is eulerian tour for graph     -> true
     */

    /**
     * ÄK1 1.1: input graph is null -> Exception
     */
    @Test
    void isEulerianTourFailGraphNull() {
        Node startNode = singleEulerGraph.getNode("1");
        int[] euler = new int[]{1, 8, 9, 7, 2, 3, 4, 5, 6};
        Tour eulerTour = new Tour(startNode, arrayToEdgeList(singleEulerGraph, euler));

        assertThrows(IllegalArgumentException.class, () ->EulerUtils.isEulerianTour(null, eulerTour));
    }

    /**
     * ÄK1 1.1: input tour is null -> Exception
     */
    @Test
    void isEulerianTourFailTourNull() {
        assertThrows(IllegalArgumentException.class, () ->EulerUtils.isEulerianTour(singleEulerGraph, null));
    }

    /**
     * ÄK2.1: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseTourSizeTooSmall() {
        int[] notEulerian = new int[]{1, 2, 3, 4, 5};
        Tour notEulerianTour = new Tour(singleEulerGraph.getNode("1"), arrayToEdgeList(singleEulerGraph, notEulerian));

        assertFalse(EulerUtils.isEulerianTour(singleEulerGraph, notEulerianTour));
    }

    /**
     * ÄK2.2: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseStartAndEndDifferent() {
        int[] notEulerian = new int[]{1, 7, 9, 8, 2, 3, 4, 6, 5};
        Tour notEulerianTour = new Tour(singleEulerGraph.getNode("1"), arrayToEdgeList(singleEulerGraph, notEulerian));

        assertFalse(EulerUtils.isEulerianTour(singleEulerGraph, notEulerianTour));
    }

    /**
     * ÄK2.3: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseTourHasDuplicateEdges() {
        int[] notEulerian = new int[]{1, 7, 9, 8, 2, 2, 3, 4, 5};
        Tour notEulerianTour = new Tour(singleEulerGraph.getNode("1"), arrayToEdgeList(singleEulerGraph, notEulerian));

        assertFalse(EulerUtils.isEulerianTour(singleEulerGraph, notEulerianTour));
    }

    /**
     * ÄK2.4: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseEdgesNotSequential() {
        int[] notEulerian1 = new int[]{7, 5, 4, 2, 3, 9, 6, 1, 8};
        int[] notEulerian2 = new int[]{6, 7, 9, 8, 5, 4, 3, 2, 1};
        Tour notEulerianTour1 = new Tour(singleEulerGraph.getNode("2"), arrayToEdgeList(singleEulerGraph, notEulerian1));
        Tour notEulerianTour2 = new Tour(singleEulerGraph.getNode("1"), arrayToEdgeList(singleEulerGraph, notEulerian2));

        assertFalse(EulerUtils.isEulerianTour(singleEulerGraph, notEulerianTour1));
        assertFalse(EulerUtils.isEulerianTour(singleEulerGraph, notEulerianTour2));
    }

    /**
     * ÄK2.5: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseWrongEdges() {
        int[] wrong = new int[]{1, 8, 9, 7, 2, 3, 4, 5, 6};
        Tour wrongTour = new Tour(singleEulerGraph.getNode("1"), arrayToEdgeList(multiEulerGraph, wrong));
        assertFalse(EulerUtils.isEulerianTour(singleEulerGraph, wrongTour));
    }

    /**
     * ÄK3.1: tour is eulerian tour for graph -> true
     */
    @Test
    void isEulerianTourTrueSingleGraph() {
        Node startNode1 = singleEulerGraph.getNode("1");
        Node startNode2 = singleEulerGraph.getNode("4");
        Node startNode3 = singleEulerGraph.getNode("2");
        Node startNode4 = singleEulerGraph.getNode("1");
        int[] euler1 = new int[]{1, 8, 9, 7, 2, 3, 4, 5, 6};
        int[] euler2 = new int[]{8, 7, 9, 3, 2, 1, 6, 5, 4};
        int[] euler3 = new int[]{2, 3, 4, 5, 6, 1, 8, 9, 7};
        int[] euler4 = new int[]{6, 5, 4, 3, 2, 7, 9, 8, 1};
        Tour eulerTour1 = new Tour(startNode1, arrayToEdgeList(singleEulerGraph, euler1));
        Tour eulerTour2 = new Tour(startNode2, arrayToEdgeList(singleEulerGraph, euler2));
        Tour eulerTour3 = new Tour(startNode3, arrayToEdgeList(singleEulerGraph, euler3));
        Tour eulerTour4 = new Tour(startNode4, arrayToEdgeList(singleEulerGraph, euler4));

        assertTrue(EulerUtils.isEulerianTour(this.singleEulerGraph, eulerTour1));
        assertTrue(EulerUtils.isEulerianTour(this.singleEulerGraph, eulerTour2));
        assertTrue(EulerUtils.isEulerianTour(this.singleEulerGraph, eulerTour3));
        assertTrue(EulerUtils.isEulerianTour(this.singleEulerGraph, eulerTour4));
    }

    /**
     * ÄK3.2: tour is eulerian tour for graph -> true
     */
    @Test
    void isEulerianTourTrueMultiGraph() {
        Node startNode1 = multiEulerGraph.getNode("1");
        Node startNode2 = multiEulerGraph.getNode("6");
        Node startNode3 = multiEulerGraph.getNode("1");
        int[] euler1 = new int[]{12, 1, 15, 6, 7, 8, 9, 5, 4, 13, 3, 2, 14, 10, 11, 16};
        int[] euler2 = new int[]{7, 14, 5, 4, 8, 10, 9, 13, 3, 2, 15, 12, 1, 11, 16, 6};
        int[] euler3 = new int[]{16, 11, 10, 14, 2, 3, 13, 4, 5, 9, 8, 7, 6, 15, 1, 12};

        Tour eulerTour1 = new Tour(startNode1, arrayToEdgeList(multiEulerGraph, euler1));
        Tour eulerTour2 = new Tour(startNode2, arrayToEdgeList(multiEulerGraph, euler2));
        Tour eulerTour3 = new Tour(startNode3, arrayToEdgeList(multiEulerGraph, euler3));

        assertTrue(EulerUtils.isEulerianTour(this.multiEulerGraph, eulerTour1));
        assertTrue(EulerUtils.isEulerianTour(this.multiEulerGraph, eulerTour2));
        assertTrue(EulerUtils.isEulerianTour(this.multiEulerGraph, eulerTour3));
    }

    /**
     * ÄK3.2: tour is eulerian tour for graph -> true
     */
    @Test
    void isEulerianTourTrueMultiGraphFirstAndLastEdgeWithSameNodes() {
        /* edge case where first edge and second edge are between same nodes */
        int[] eulerEdge = new int[]{1, 6, 5, 4, 13, 9, 7, 8, 3, 2, 14, 10, 11, 16, 12, 15};
        Node startNode = multiEulerGraph.getNode("2");
        Tour tour = new Tour(startNode, arrayToEdgeList(multiEulerGraph, eulerEdge));

        assertTrue(EulerUtils.isEulerianTour(multiEulerGraph, tour));
    }

    private List<Edge> arrayToEdgeList(Graph graph, int[] array) {
        return Arrays.stream(array).mapToObj(i -> (Edge) graph.getEdge(String.valueOf(i))).toList();
    }


}
