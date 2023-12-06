package gkap.aufgabe02;

import gkap.aufgabe01.GraphUtils;
import org.graphstream.graph.Graph;
import org.graphstream.algorithm.ConnectedComponents;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GraphGeneratorTest {

    /* 1: Create Random Graph
       ÄK1:     n < 1,        ->  Exception
       ÄK2:     m < 0,        ->  Exception
       ÄK3:     name invalid  ->  Exception
       ÄK4:     valid graph   ->  random Graph
     */

    /**
     * ÄK1: nodeCount < 1
     * Expected Behavior: IllegalArgumentException.
     */
    @Test
    void createRandomGraphFailNodeCountBelowOne() {
        int edgeCountOK = 2;
        int nodeCountFail1 = 0;
        int nodeCountFail2 = -1;

        assertThrows(IllegalArgumentException.class, () -> GraphGenerator.createRandomGraph("fail", nodeCountFail1, edgeCountOK));
        assertThrows(IllegalArgumentException.class, () -> GraphGenerator.createRandomGraph("fail", nodeCountFail2, edgeCountOK));
    }

    /**
     * ÄK 2: egdecount < 0
     * Expected Behavior: IllegalArgumentException.
     *
     * @author FG
     */
    @Test
    void createRandomGraphFailEdgeCountBelowZero() {

        int knotenZahlOK = 2;
        int kantenZahlFail = -1;
        assertThrows(IllegalArgumentException.class, () -> GraphGenerator.createRandomGraph("fehlschlag", knotenZahlOK, kantenZahlFail));
    }

    /**
     * ÄK 3: Invalid graph name
     * Expected behavior: IllegalArgumentException
     */
    @Test
    void createRandomGraphFailInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> GraphGenerator.createRandomGraph("", 10, 10));
        assertThrows(IllegalArgumentException.class, () -> GraphGenerator.createRandomGraph(null, 10, 10));
    }

    /**
     * ÄK4.1: Boundary values: Nodes: 1, Edges: 0
     * Expected Behavior: creates randomized graph.
     */
    @Test
    void createRandomGraphSuccessBoundaryNode1Edge0() {
        int testNodeCount = 1;
        int testEdgeCount = 0;
        Graph graph = GraphGenerator.createRandomGraph("success", testNodeCount, testEdgeCount);

        assertEquals(testEdgeCount, graph.getEdgeCount());
        assertEquals(testNodeCount, graph.getNodeCount());
        assertFalse(GraphUtils.hasNegativeEdgeWeightOrNone(graph));
    }

    /**
     * ÄK4.2 More Edges, than Nodes
     * Expected Behavior: creates randomized graph.
     */
    @Test
    void createRandomGraphSuccessMoreEdgesThanNodes() {
        int testNodeCount = 20;
        int testEdgeCount = 25;
        Graph graph = GraphGenerator.createRandomGraph("success", testNodeCount, testEdgeCount);

        assertEquals(testEdgeCount, graph.getEdgeCount());
        assertEquals(testNodeCount, graph.getNodeCount());
        assertFalse(GraphUtils.hasNegativeEdgeWeightOrNone(graph));
    }


    /* 2: Create Random Connected Graph
       ÄK1:     n < 1,        ->  Exception
       ÄK2:     m < 0,        ->  Exception
       ÄK3:     m < (n-1),    ->  Exception
       ÄK4:     name invalid  ->  Exception
       ÄK5:     valid graph   ->  random Graph
     */

    /**
     * ÄK1: nodeCount < 0
     * Expected Behavior: IllegalArgumentException.
     */
    @Test
    void createRandomConnectedGraphFailNodeCountBelowZero() {
        int testNodeCountFail1 = -1;
        int testNodeCountFail2 = -100;
        int testEdgeCount = 15;

        assertThrows(IllegalArgumentException.class, () -> GraphGenerator.createRandomConnectedGraph("fail", testNodeCountFail1, testEdgeCount));
        assertThrows(IllegalArgumentException.class, () -> GraphGenerator.createRandomConnectedGraph("fail", testNodeCountFail2, testEdgeCount));
    }

    /**
     * ÄK2: edgeCount < 0
     * Expected Behavior: IllegalArgumentException.
     */
    @Test
    void createRandomConnectedGraphFailEdgeCountBelowZero() {
        int edgeCountOK = 0;
        int edgeCountFail = -1;
        int nodeCountOK = 1;

        assertThrows(IllegalArgumentException.class, () -> GraphGenerator.createRandomConnectedGraph("fail", nodeCountOK, edgeCountFail));
        assertDoesNotThrow(() -> GraphGenerator.createRandomConnectedGraph("success", nodeCountOK, edgeCountOK));
    }

    /**
     * ÄK3: edgeCount < (nodeCount-1)
     * Expected Behavior: IllegalArgumentException.
     */
    @Test
    void createRandomConnectedGraphFailEdgeCountTooSmall() {
        int edgeCountFail1 = 0;
        int nodeCountOK1 = 2;
        int edgeCountFail2 = 17;
        int nodeCountOK2 = 20;
        int edgeCountOK = 19;
        int nodeCountOK = 20;

        assertThrows(IllegalArgumentException.class, () -> GraphGenerator.createRandomConnectedGraph("fail", nodeCountOK1, edgeCountFail1));
        assertThrows(IllegalArgumentException.class, () -> GraphGenerator.createRandomConnectedGraph("fail", nodeCountOK2, edgeCountFail2));
        assertDoesNotThrow(() -> GraphGenerator.createRandomConnectedGraph("success", nodeCountOK, edgeCountOK));
    }

    /**
     * ÄK 4: Invalid graph name
     * Expected behavior: IllegalArgumentException
     */
    @Test
    void createRandomConnectedGraphFailInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> GraphGenerator.createRandomConnectedGraph("", 10, 10));
        assertThrows(IllegalArgumentException.class, () -> GraphGenerator.createRandomConnectedGraph(null, 10, 10));
    }

    /**
     * ÄK 5.1: egdecase nodeCount = 1
     * Expected behavior: Graph with one node and one connected component.
     */
    @Test
    void createRandomConnectedGraphSuccessEgdeCase() {
        int knotenZahl = 1;
        int kantenZahl = 0;

        Graph testGraph = GraphGenerator.createRandomConnectedGraph("success", knotenZahl, kantenZahl);

        ConnectedComponents cc = new ConnectedComponents();
        cc.init(testGraph);
        assertEquals(1, cc.getConnectedComponentsCount());
        assertEquals(1, testGraph.getNodeCount());
        assertEquals(0, testGraph.getEdgeCount());
        assertFalse(GraphUtils.hasNegativeEdgeWeightOrNone(testGraph));
    }

    /**
     * ÄK 5.2: nodeCount > 1 and egdeCount > nodeCount
     * Expected behavior: Randomized graph with one connected component.
     */
    @Test
    void createRandomConnectedGraphSuccess() {
        int knotenZahl = 20;
        int kantenZahl = 25;

        Graph testGraph = GraphGenerator.createRandomConnectedGraph("success2", knotenZahl, kantenZahl);

        ConnectedComponents cc = new ConnectedComponents();
        cc.init(testGraph);
        assertEquals(1, cc.getConnectedComponentsCount());
        assertEquals(knotenZahl, testGraph.getNodeCount());
        assertEquals(kantenZahl, testGraph.getEdgeCount());
        assertFalse(GraphUtils.hasNegativeEdgeWeightOrNone(testGraph));
    }

}
