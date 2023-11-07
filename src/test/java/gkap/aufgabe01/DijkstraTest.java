package gkap.aufgabe01;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.DefaultGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.FileNotFoundException;
import java.util.List;

public class DijkstraTest {

    private Graph testGraph; //2023-11-04: FG: ein einfacher Graph für die Tests getShortestPathToFailMissingTargetNode, getShortestPathToSuccess

    @Test
    public void calculateShortestPathsSuccessOneNode() {
        Graph graph = new DefaultGraph("oneNode");
        graph.addNode("v1");

        Dijkstra dijkstra = new Dijkstra(graph, "v1");
        dijkstra.calculateShortestPaths();
        int path = dijkstra.getShortestPathCost("v1");
        assertEquals(0, path);
    }

    @Test
    public void calculateShortestPathsSuccessWithComplexGraphUndirected() {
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

    @Test
    public void calculateShortestPathsSuccessWithComplexGraphUndirectedInputGraph() throws FileNotFoundException {
        Graph graph = GraphFormat.readFromFile("src/main/resources/graph_dateien/graph09.grph", true);

        checkDijkstraResultTwoWay(graph, "a", "l");
    }

    @Test
    public void calculateShortestPathsSuccessWithComplexGraphUndirectedTwoPathsPossible() {
        Graph graph = new DefaultGraph("testgraph");
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1").addAttribute(GraphFormat.WEIGHT, 20);
        graph.addEdge("e2", "1", "3").addAttribute(GraphFormat.WEIGHT, 80);
        graph.addEdge("e3", "0", "2").addAttribute(GraphFormat.WEIGHT, 30);
        graph.addEdge("e4", "2", "3").addAttribute(GraphFormat.WEIGHT, 20);
        graph.addEdge("e5", "3", "6").addAttribute(GraphFormat.WEIGHT, 20);
        graph.addEdge("e6", "1", "4").addAttribute(GraphFormat.WEIGHT, 30);
        graph.addEdge("e7", "4", "5").addAttribute(GraphFormat.WEIGHT, 10);
        graph.addEdge("e8", "5", "x").addAttribute(GraphFormat.WEIGHT, 20);
        graph.addEdge("e9", "6", "x").addAttribute(GraphFormat.WEIGHT, 10);

        checkDijkstraResultTwoWay(graph, "0", "x");
    }

    @Test
    public void calculateShortestPathsSuccessWithComplexGraphDirectedTwoPathsPossible() {
        Graph graph = new DefaultGraph("testgraph");
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "s", "1", true).addAttribute(GraphFormat.WEIGHT, 20);
        graph.addEdge("e2", "1", "3", true).addAttribute(GraphFormat.WEIGHT, 80);
        graph.addEdge("e3", "0", "2", true).addAttribute(GraphFormat.WEIGHT, 30);
        graph.addEdge("e4", "2", "3", true).addAttribute(GraphFormat.WEIGHT, 20);
        graph.addEdge("e5", "3", "6", true).addAttribute(GraphFormat.WEIGHT, 20);
        graph.addEdge("e6", "1", "4", true).addAttribute(GraphFormat.WEIGHT, 30);
        graph.addEdge("e7", "4", "5", true).addAttribute(GraphFormat.WEIGHT, 10);
        graph.addEdge("e8", "5", "x", true).addAttribute(GraphFormat.WEIGHT, 20);
        graph.addEdge("e9", "6", "x", true).addAttribute(GraphFormat.WEIGHT, 10);

        checkDijkstraResultTwoWay(graph, "s", "x");
    }

    @Test
    public void calculateShortestPathsSuccessWithComplexGraphDirectedTwoPathsPossibleInputGraph() throws FileNotFoundException {
        Graph graph = GraphFormat.readFromFile("src/main/resources/graph_dateien/graph04.grph", true);

        checkDijkstraResultTwoWay(graph, "s", "v8");
    }

    @Test
    public void calculateShortestPathsSuccessWithComplexGraphDirected() {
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

    @Test
    public void calculateShortestPathsSuccessWithUnreachableNodes() {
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
     * Check if the TargetNode is missing in the resulting List of Nodes.
     * The test succued if the user try to reach a node, which isn't a node of the given graph,
     * cause the Methode throws an IllegalArgumentException.
     *
     * @author FG
     */
    @Test
    public void getShortestPathToFailMissingTargetNode() {
        Dijkstra testDij = new Dijkstra(this.testGraph, "v1");

        assertThrows(IllegalArgumentException.class, () -> testDij.getShortestPathTo("v5"));
    }

    /**
     * Check if the TargetNode is contained in the resulting List of Nodes.
     *
     * @author FG
     */
    @Test
    public void getShortestPathToSuccess() {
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

    @Test
    public void dijkstraInitializingFailStartNodeNotInGraph() {
        Graph simpleTestGraph = new DefaultGraph("simpleTestGraph");
        simpleTestGraph.addNode("v1").addAttribute("weight", 1);
        simpleTestGraph.addNode("v2");
        simpleTestGraph.addNode("v3");
        simpleTestGraph.addEdge("e1", "v1", "v2");
        simpleTestGraph.addEdge("e2", "v2", "v3");

        assertThrows(IllegalArgumentException.class, () -> new Dijkstra(simpleTestGraph, "v7"));
    }

    @Test
    public void dijkstraInitializingFailGraphNotConnected() {
        Graph simpleTestGraph = new DefaultGraph("simpleTestGraph");
        simpleTestGraph.addNode("v1").addAttribute("weight", 1);
        simpleTestGraph.addNode("v2");
        simpleTestGraph.addNode("v3");
        simpleTestGraph.addNode("v4");
        simpleTestGraph.addNode("v5");
        simpleTestGraph.addEdge("e1", "v1", "v2").addAttribute("weight", 1);
        simpleTestGraph.addEdge("e2", "v2", "v3").addAttribute("weight", 2);
        simpleTestGraph.addEdge("e3", "v4", "v5").addAttribute("weight", 17);

        assertThrows(IllegalArgumentException.class, () -> new Dijkstra(simpleTestGraph, "v1"));
    }

    @Test
    public void getShortestPathCostFailTargetNotInGraph() {
        Graph simpleTestGraph = new DefaultGraph("simpleTestGraph");
        simpleTestGraph.addNode("v1").addAttribute("weight", 1);
        simpleTestGraph.addNode("v2");
        simpleTestGraph.addNode("v3");
        simpleTestGraph.addEdge("e1", "v1", "v2").addAttribute("weight", 1);
        simpleTestGraph.addEdge("e2", "v2", "v3").addAttribute("weight", 2);
        Dijkstra testDijkstra = new Dijkstra(simpleTestGraph, "v1");

        assertThrows(IllegalArgumentException.class, () -> testDijkstra.getShortestPathCost("v4"));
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
    private void checkDijkstraResultTwoWay(Graph graph, String node1, String node2) {
        checkDijkstraResult(graph, node1, node2);
        checkDijkstraResult(graph, node2, node1);
    }

    private void checkDijkstraResult(Graph graph, String startNode, String targetNode) {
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
     * Preparation Methode, which ist execute before each single test,
     * Prepares a simple Graph.
     *
     * @author FG
     */
    @BeforeEach
    private void createTestGraph() {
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


    /**
     * Check if the TargetNode is missing in the resulting List of Nodes.
     * The test succued if the user try to reach a node, which isn't a node of the given graph,
     * cause the Methode throws an IllegalArgumentException.
     * @author FG
     */
    @Test
    public void getShortestPathToFailMissingTargetNode_fg(){
        Dijkstra testDij = new Dijkstra(this.testGraph,"v1");
        try{
            List<String> path = testDij.getShortestPathTo("v5");
        }catch(IllegalArgumentException iea){
            return;
        }

    }
    /**
     * Check if the TargetNode is contained in the resulting List of Nodes.
     * @author FG
     */
    @Test
    public void getShortestPathToSuccessFoundTargetNode(){
        Dijkstra testDij = new Dijkstra(testGraph,"v1");
        String targetNode = "v4";
        List<String> path=null ;
        try{
            testDij.calculateShortestPaths();
            path = testDij.getShortestPathTo(targetNode);
        }catch(IllegalArgumentException iae){
            fail(iae.getMessage());
        }catch(Exception e){
            fail(e.getMessage());
        }
        assertTrue(path.contains(targetNode));
    }

    /**
     * Tests the Behavior of Dijkstra Object, given the case, the graph contains a loop.
     * Expected Behavior: Dijkstra Objekt, methode calculateShortestPaths should throws a certain Exception.
     */
    @Test
    public void calculateShortestPathsFailContainsLoop(){

        try{
            testGraph.addEdge("loop","v1","v1").addAttribute(GraphFormat.WEIGHT,1);
            Dijkstra testDij = new Dijkstra(testGraph,"v1");
            String targetNode = "v4";
            testDij.calculateShortestPaths();
        }catch(IllegalArgumentException iae){
            assertTrue(iae.getMessage().equals("Preconditions unfulfilled"));
        }catch(Exception e){
            fail(e.getMessage());
        }
  }

    /**
     * Tests the Behavior of Dijkstra Object, given the case, the graph contains negativ edge weight.
     * Expected Behavior: Dijkstra Objekt, methode calculateShortestPaths should throw a certain Exception.
     */
    @Test
    public void calculateShortestPathsFailNegativEdgeWeight(){
        try{
            testGraph.getEdge("e1").setAttribute(GraphFormat.WEIGHT,-1);
            Dijkstra testDij = new Dijkstra(testGraph,"v1");
            String targetNode = "v4";
            testDij.calculateShortestPaths();
        }catch(IllegalArgumentException iae){
            assertTrue(iae.getMessage().equals("Preconditions unfulfilled"));
        }catch(Exception e){
            fail(e.getMessage());
        }
    }

}
