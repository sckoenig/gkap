package gkap.aufgabe01;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.DefaultGraph;
import org.graphstream.graph.implementations.MultiGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.util.List;

class DijkstraTest {

    private Graph testGraph; //2023-11-04: FG: ein einfacher Graph für die Tests getShortestPathToFailMissingTargetNode, getShortestPathToSuccess

    /* Test 3: Dijkstra Algorithm */

    /**
     * ÄK1 (1): Graph with one node.
     * Expected Behavior: terminates, node has distance of 0
     */
    @Test
    void calculateShortestPathsSuccessOneNode() {
        Graph graph = new DefaultGraph("oneNode");
        graph.addNode("v1");

        Dijkstra dijkstra = new Dijkstra(graph, "v1");
        dijkstra.calculateShortestPaths();
        int path = dijkstra.getShortestPathCost("v1");
        assertEquals(0, path);
    }

    /**
     * ÄK1 (2): Unidirected Graph with several nodes and edges.
     * Expected Behavior: calculates shortest paths to every node from starting node.
     */
    @Test
    void calculateShortestPathsSuccessWithComplexGraphUndirected() {
        Graph graph = new DefaultGraph("testgraph");
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1").addAttribute(GraphFormat.WEIGHT, 2);
        graph.addEdge("e2", "1", "3").addAttribute(GraphFormat.WEIGHT, 5);
        graph.addEdge("e3", "0", "2").addAttribute(GraphFormat.WEIGHT, 6);
        graph.addEdge("e4", "2", "3").addAttribute(GraphFormat.WEIGHT, 8);
        graph.addEdge("e5", "3", "5").addAttribute(GraphFormat.WEIGHT, 15);
        graph.addEdge("e6", "3", "4").addAttribute(GraphFormat.WEIGHT, 10);
        graph.addEdge("e7", "4", "6").addAttribute(GraphFormat.WEIGHT, 2);
        graph.addEdge("e8", "4", "5").addAttribute(GraphFormat.WEIGHT, 6);
        graph.addEdge("e9", "5", "6").addAttribute(GraphFormat.WEIGHT, 6);

        checkDijkstraResultTwoWay(graph, "0", "6");
    }

    /**
     * ÄK1 (2): Directed Graph with several nodes and edges.
     * Expected Behavior: calculates shortest paths to every node from starting node.
     */
    @Test
    void calculateShortestPathsSuccessWithComplexGraphDirected() {
        Graph graph = new DefaultGraph("testgraph");
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1", true).addAttribute(GraphFormat.WEIGHT, 2);
        graph.addEdge("e2", "1", "3", true).addAttribute(GraphFormat.WEIGHT, 5);
        graph.addEdge("e3", "0", "2", true).addAttribute(GraphFormat.WEIGHT, 6);
        graph.addEdge("e4", "2", "3", true).addAttribute(GraphFormat.WEIGHT, 8);
        graph.addEdge("e5", "3", "5", true).addAttribute(GraphFormat.WEIGHT, 15);
        graph.addEdge("e6", "3", "4", true).addAttribute(GraphFormat.WEIGHT, 10);
        graph.addEdge("e7", "4", "6", true).addAttribute(GraphFormat.WEIGHT, 2);
        graph.addEdge("e8", "4", "5", true).addAttribute(GraphFormat.WEIGHT, 6);
        graph.addEdge("e9", "5", "6", true).addAttribute(GraphFormat.WEIGHT, 6);

        checkDijkstraResultTwoWay(graph, "0", "6");
    }


    /**
     * ÄK1 (3): Graph with one unreachable Node.
     * Expected Behavior: calculates shortest paths to every node from starting node. Unreachable Node should have a distance
     * of Integer.MAX_VALUE and an empty path.
     */
    @Test
    void calculateShortestPathsSuccessWithUnreachableNodes() {
        Graph graph = new DefaultGraph("testgraph");
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1", true).addAttribute(GraphFormat.WEIGHT, 2);
        graph.addEdge("e2", "1", "3", true).addAttribute(GraphFormat.WEIGHT, 5);
        graph.addEdge("e3", "0", "2", true).addAttribute(GraphFormat.WEIGHT, 6);
        graph.addEdge("e4", "2", "3", true).addAttribute(GraphFormat.WEIGHT, 8);
        graph.addEdge("e5", "5", "3", true).addAttribute(GraphFormat.WEIGHT, 15);
        graph.addEdge("e6", "5", "6", true).addAttribute(GraphFormat.WEIGHT, 13);

        Dijkstra dijkstra = new Dijkstra(graph, "0");
        dijkstra.calculateShortestPaths();

        assertEquals(Integer.MAX_VALUE, dijkstra.getShortestPathCost("5"));
        assertEquals(Integer.MAX_VALUE, dijkstra.getShortestPathCost("6"));
        assertTrue(dijkstra.getShortestPathTo("5").isEmpty());
    }

    /**
     * ÄK2 (1): Graph with multiple edge.
     * Expected Behavior: terminates and calculates a path for reachable nodes.
     */
    @Test
    void calculateShortestPathsSuccessGraphMultipleEdge() {
        Graph simpleTestGraph = new MultiGraph("simpleTestGraph");
        simpleTestGraph.setStrict(false);
        simpleTestGraph.setAutoCreate(true);
        simpleTestGraph.addNode("v1").addAttribute("weight", 1);
        simpleTestGraph.addNode("v2");
        simpleTestGraph.addNode("v3");
        simpleTestGraph.addNode("v4");
        simpleTestGraph.addNode("v5");
        simpleTestGraph.addEdge("e1", "v1", "v2").addAttribute("weight", 1);
        simpleTestGraph.addEdge("e2", "v2", "v3").addAttribute("weight", 2);
        simpleTestGraph.addEdge("e3", "v2", "v3").addAttribute("weight", 5);
        simpleTestGraph.addEdge("e4", "v3", "v4").addAttribute("weight", 2);
        simpleTestGraph.addEdge("e5", "v4", "v5").addAttribute("weight", 17);
        Dijkstra dijkstra = new Dijkstra(simpleTestGraph, "v1");
        dijkstra.calculateShortestPaths();

        assertEquals(0, dijkstra.getShortestPathCost("v1"));
        assertNotEquals(Integer.MAX_VALUE, dijkstra.getShortestPathCost("v2"));
        assertNotEquals(Integer.MAX_VALUE, dijkstra.getShortestPathCost("v3"));
        assertNotEquals(Integer.MAX_VALUE, dijkstra.getShortestPathCost("v4"));
        assertNotEquals(Integer.MAX_VALUE, dijkstra.getShortestPathCost("v5"));
    }

    /**
     * ÄK2 (2): unconnected Graph.
     * Expected Behavior: terminates, calculates a path to reachable nodes.
     */
    @Test
    void calculateShortestPathsSuccessGraphNotConnected() {
        Graph simpleTestGraph = new DefaultGraph("simpleTestGraph");
        simpleTestGraph.setStrict(false);
        simpleTestGraph.setAutoCreate(true);
        simpleTestGraph.addNode("v1").addAttribute("weight", 1);
        simpleTestGraph.addNode("v2");
        simpleTestGraph.addNode("v3");
        simpleTestGraph.addNode("v4");
        simpleTestGraph.addNode("v5");
        simpleTestGraph.addEdge("e1", "v1", "v2").addAttribute("weight", 1);
        simpleTestGraph.addEdge("e2", "v2", "v3").addAttribute("weight", 2);
        simpleTestGraph.addEdge("e3", "v4", "v5").addAttribute("weight", 17);
        Dijkstra dijkstra = new Dijkstra(simpleTestGraph, "v1");
        dijkstra.calculateShortestPaths();

        assertEquals(Integer.MAX_VALUE, dijkstra.getShortestPathCost("v4"));
        assertEquals(Integer.MAX_VALUE, dijkstra.getShortestPathCost("v5"));
        assertTrue(dijkstra.getShortestPathTo("v5").isEmpty());
        assertNotEquals(Integer.MAX_VALUE, dijkstra.getShortestPathCost("v1"));
        assertNotEquals(Integer.MAX_VALUE, dijkstra.getShortestPathCost("v2"));
        assertNotEquals(Integer.MAX_VALUE, dijkstra.getShortestPathCost("v3"));
    }

    /**
     * ÄK3: Negative Edge Weight.
     * Expected Behavior: Initializing Dijkstra object should throw Exception for failed precondition.
     */
    @Test
    void initializingDijkstraFailNegativEdgeWeight(){
        testGraph.getEdge("e1").setAttribute(GraphFormat.WEIGHT,-1);
        assertThrows(IllegalArgumentException.class, () -> new Dijkstra(testGraph,"v1"));
    }

    /**
     * ÄK4: Startnode not in graph
     * Expected Behavior: Initializing Dijkstra object should throw Exception for failed precondition.
     */
    @Test
    void initializingDijkstraFailStartNodeUnknown(){
        assertThrows(IllegalArgumentException.class, () -> new Dijkstra(testGraph,"xxx"));
    }


    /* Test 4: Retrieving path after Dijkstra Algorithm */

    /**
     * ÄK1: Target node in Graph
     * Expected Behavior: Return shortest path as list.
     */
    @Test
    void getShortestPathToSuccess() {
        String startNode = "v1";
        Dijkstra testDij = new Dijkstra(testGraph, startNode);
        String targetNode = "v4";
        List<String> path = null;
        try {
            testDij.calculateShortestPaths();
            path = testDij.getShortestPathTo(targetNode);
        } catch (Exception e) {
            fail(e.getMessage());
        }
        assertTrue(path.contains(startNode));
        assertTrue(path.contains(targetNode));
    }

    /**
     * ÄK2: Target node unreachbale
     * Expected Behavior: Retrieved path should be empty.
     */
    @Test
    void getShortestPathToFailTargetNodeUnreachbale() {
        Graph simpleTestGraph = new DefaultGraph("simpleTestGraph");
        simpleTestGraph.setStrict(false);
        simpleTestGraph.setAutoCreate(true);
        simpleTestGraph.addNode("v1");
        simpleTestGraph.addNode("v2");
        Dijkstra testDij = new Dijkstra(this.testGraph, "v1");
        assertTrue(testDij.getShortestPathTo("v2").isEmpty());
    }

    /**
     * ÄK3: Target node not in Graph
     * Expected Behavior: Retrieving path should throw Exception for failed precondition.
     */
    @Test
    void getShortestPathToFailTargetNodeNotInGraph() {
        Dijkstra testDij = new Dijkstra(this.testGraph, "v1");
        assertThrows(IllegalArgumentException.class, () -> testDij.getShortestPathTo("v5"));
    }

    /* Test 5: Retrieve shortest path cost after Dijkstra Algorithm
    * Note: ÄK1 (success) and ÄK2 (unreachable target node) are already tested in Test 3: ÄK1 and ÄK2 */

    /**
     * ÄK3: Target node not in graph
     * Expected Behavior: Retrieving path cost should throw Exception for failed precondition.
     */
    @Test
    void getShortestPathCostFailTargetNotInGraph() {
        Graph simpleTestGraph = new DefaultGraph("simpleTestGraph");
        simpleTestGraph.addNode("v1").addAttribute("weight", 1);
        simpleTestGraph.addNode("v2");
        simpleTestGraph.addNode("v3");
        simpleTestGraph.addEdge("e1", "v1", "v2").addAttribute("weight", 1);
        simpleTestGraph.addEdge("e2", "v2", "v3").addAttribute("weight", 2);
        Dijkstra testDijkstra = new Dijkstra(simpleTestGraph, "v1");

        assertThrows(IllegalArgumentException.class, () -> testDijkstra.getShortestPathCost("v4"));
    }

    /* Given Example Graphs */

    @Test
    void calculateShortestPathsSuccessWithExampleGraph05() throws IOException {
        Graph graph = GraphFormat.readFromFile("src/main/resources/gkap1/graph05.grph", true);

        checkDijkstraResultTwoWay(graph, "v1", "v7");
    }

    @Test
    void calculateShortestPathsSuccessWithExampleGraph04() throws IOException {
        Graph graph = GraphFormat.readFromFile("src/main/resources/gkap1/graph04.grph", true);

        checkDijkstraResultTwoWay(graph, "s", "v8");
    }

    @Test
    void calculateShortestPathsSuccessWithExampleGraph08() throws IOException {
        Graph graph = GraphFormat.readFromFile("src/main/resources/gkap1/graph08.grph", true);

        checkDijkstraResultTwoWay(graph, "v1", "v8");
    }


    /* utility methods */

    /**
     * Checks results by comparing to graphstream's dijkstra implementation's results.
     * Checks both directions startnode->endnode and endnode->startnode.
     *
     * @param graph graph
     * @param node1 node
     * @param node2 node
     */
    void checkDijkstraResultTwoWay(Graph graph, String node1, String node2) {
        checkDijkstraResult(graph, node1, node2);
        checkDijkstraResult(graph, node2, node1);
    }

    void checkDijkstraResult(Graph graph, String startNode, String targetNode) {
        org.graphstream.algorithm.Dijkstra gsDijkstra = new org.graphstream.algorithm.Dijkstra(org.graphstream.algorithm.Dijkstra.Element.EDGE, null, "weight");
        gsDijkstra.init(graph);
        gsDijkstra.setSource(graph.getNode(startNode));
        gsDijkstra.compute();

        Dijkstra dijkstra = new Dijkstra(graph, startNode);
        dijkstra.calculateShortestPaths();

        double gsPathCost = gsDijkstra.getPathLength(graph.getNode(targetNode));
        int pathCost = dijkstra.getShortestPathCost(targetNode);
        if (gsPathCost == Double.POSITIVE_INFINITY) { //unreachable
            assertEquals(Integer.MAX_VALUE, pathCost);
        } else {
            assertEquals(gsDijkstra.getPathLength(graph.getNode(targetNode)), dijkstra.getShortestPathCost(targetNode));
        }
    }

    /**
     * Preparation Methode, which is executed before each test,
     * Prepares a simple Graph.
     */
    @BeforeEach
    void createTestGraph() {
        Graph _testGraph = new DefaultGraph("TestGraph");
        _testGraph.addNode("v1");
        _testGraph.addNode("v2");
        _testGraph.addNode("v3");
        _testGraph.addNode("v4");
        _testGraph.addEdge("e1", "v1", "v2").addAttribute(GraphFormat.WEIGHT, 1);
        _testGraph.addEdge("e2", "v2", "v3").addAttribute(GraphFormat.WEIGHT, 1);
        _testGraph.addEdge("e3", "v3", "v4").addAttribute(GraphFormat.WEIGHT, 1);

        testGraph = _testGraph;
    }

}
