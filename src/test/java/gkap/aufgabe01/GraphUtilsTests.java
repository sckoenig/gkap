package gkap.aufgabe01;

import org.graphstream.graph.*;
import org.graphstream.graph.implementations.DefaultGraph;

import org.graphstream.graph.implementations.MultiGraph;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GraphUtilsTests {

    @Test
    public void hasNegativeEdgesFalse() {
        Graph testGraph = new DefaultGraph("Testgraph");
        testGraph.addNode("v1");
        testGraph.addNode("v2");
        testGraph.addEdge("e1", "v1", "v2").addAttribute(GraphFormat.WEIGHT, 100);
        testGraph.addEdge("e2", "v1", "v1").addAttribute(GraphFormat.WEIGHT, 200);

        assertFalse(GraphUtils.hasNegativeEdgeWeightOrNone(testGraph));
    }

    @Test
    public void hasNegativeEdgesTrueNoEdgeWeight() {
        Graph testGraph = new DefaultGraph("Testgraph");
        testGraph.addNode("v1");
        testGraph.addNode("v2");
        testGraph.addEdge("e1", "v1", "v2");
        testGraph.addEdge("e2", "v1", "v1");

        assertTrue(GraphUtils.hasNegativeEdgeWeightOrNone(testGraph));
    }


    @Test
    public void hasNegativeEdgesTrueNegativeEdgeWeight() {
        Graph testGraph = new DefaultGraph("Testgraph");
        testGraph.addNode("v1");
        testGraph.addNode("v2").addAttribute(GraphFormat.WEIGHT, 11);
        testGraph.addEdge("e2", "v1", "v1").addAttribute(GraphFormat.WEIGHT, -11);

        assertTrue(GraphUtils.hasNegativeEdgeWeightOrNone(testGraph));
    }

    @Test
    public void containsLoopTrue() {
        Graph testGraph = new DefaultGraph("Testgraph");
        testGraph.addNode("v1");
        testGraph.addNode("v2");
        testGraph.addEdge("e1", "v1", "v2");
        testGraph.addEdge("e2", "v1", "v1");

        assertTrue(GraphUtils.containsLoops(testGraph));
    }

    @Test
    public void containsLoopFalse() {
        Graph testGraph = new DefaultGraph("Testgraph");
        testGraph.addNode("v1");
        testGraph.addNode("v2");
        testGraph.addEdge("e1", "v1", "v2");

        assertFalse(GraphUtils.containsLoops(testGraph));
    }


    @Test
    public void isConnectedWithConnectedGraph() {
        Graph testGraph = new DefaultGraph("Testgraph");
        testGraph.addNode("v1");
        testGraph.addNode("v2");
        testGraph.addNode("v3");
        testGraph.addEdge("e1", "v1", "v2");
        testGraph.addEdge("e2", "v2", "v3");

        assertTrue(GraphUtils.isConnected(testGraph));
    }

    @Test
    public void isConnectedWithUnconnectedGraph() {
        Graph testGraph = new DefaultGraph("Testgraph");
        testGraph.addNode("v1");
        testGraph.addNode("v2");
        testGraph.addNode("v3");
        testGraph.addEdge("e1", "v1", "v2");

        assertFalse(GraphUtils.isConnected(testGraph));
    }

    @Test
    public void equalsSameGraphWithOutAttribute(){
        Graph testGraph1 = new DefaultGraph("Testgraph");
        testGraph1.addNode("v1");
        testGraph1.addNode("v2");
        testGraph1.addEdge("e1", "v1", "v2");
        testGraph1.addEdge("e2", "v1", "v1");
        Graph testGraph2 = new DefaultGraph("Testgraph");
        testGraph2.addNode("v1");
        testGraph2.addNode("v2");
        testGraph2.addEdge("e1", "v1", "v2");
        testGraph2.addEdge("e2", "v1", "v1");

        assertTrue(GraphUtils.equals(testGraph1, testGraph1));
        assertTrue(GraphUtils.equals(testGraph1, testGraph2));
        assertTrue(GraphUtils.equals(testGraph2, testGraph1));
    }

    @Test
    public void equalsSameGraphWithAttribute(){
        Graph testGraph1 = new DefaultGraph("Testgraph");
        testGraph1.addNode("v1").setAttribute(GraphFormat.ATTRIBUTE, 125);
        testGraph1.addNode("v2");
        testGraph1.addEdge("e1", "v1", "v2").setAttribute(GraphFormat.WEIGHT, 33);
        testGraph1.addEdge("e2", "v1", "v1");
        Graph testGraph2 = new DefaultGraph("Testgraph");
        testGraph2.addNode("v1").setAttribute(GraphFormat.ATTRIBUTE, 125);
        testGraph2.addNode("v2");
        testGraph2.addEdge("e1", "v1", "v2").setAttribute(GraphFormat.WEIGHT, 33);
        testGraph2.addEdge("e2", "v1", "v1");

        assertTrue(GraphUtils.equals(testGraph1, testGraph2));
        assertTrue(GraphUtils.equals(testGraph2, testGraph1));
    }

    @Test
    public void equalsDifferentGraphWithDifferentAttribute(){
        Graph testGraph1 = new DefaultGraph("Testgraph");
        testGraph1.addNode("v1").setAttribute(GraphFormat.ATTRIBUTE, 125);
        testGraph1.addNode("v2").setAttribute(GraphFormat.ATTRIBUTE, 124);
        testGraph1.addEdge("e1", "v1", "v2");
        testGraph1.addEdge("e2", "v1", "v1");
        Graph testGraph2 = new DefaultGraph("Testgraph");
        testGraph2.addNode("v1").setAttribute(GraphFormat.ATTRIBUTE, 123);
        testGraph2.addNode("v2").setAttribute(GraphFormat.ATTRIBUTE, 122);
        testGraph2.addEdge("e1", "v1", "v2");
        testGraph2.addEdge("e2", "v1", "v1");
        Graph testGraph3 = new DefaultGraph("Testgraph");
        testGraph3.addNode("v1");
        testGraph3.addNode("v2");
        testGraph3.addEdge("e1", "v1", "v2");
        testGraph3.addEdge("e2", "v1", "v1");

        assertFalse(GraphUtils.equals(testGraph1, testGraph2));
        assertFalse(GraphUtils.equals(testGraph2, testGraph1));
        assertFalse(GraphUtils.equals(testGraph1, testGraph3));
        assertFalse(GraphUtils.equals(testGraph3, testGraph1));
    }

    @Test
    public void equalsDifferentGraphWithDifferentWeights(){
        Graph testGraph1 = new DefaultGraph("Testgraph");
        testGraph1.addNode("v1");
        testGraph1.addNode("v2");
        testGraph1.addEdge("e1", "v1", "v2").addAttribute(GraphFormat.WEIGHT, 44);
        testGraph1.addEdge("e2", "v1", "v1");
        Graph testGraph2 = new DefaultGraph("Testgraph");
        testGraph2.addNode("v1");
        testGraph2.addNode("v2");
        testGraph2.addEdge("e1", "v1", "v2").addAttribute(GraphFormat.WEIGHT, 43);
        testGraph2.addEdge("e2", "v1", "v1");
        Graph testGraph3 = new DefaultGraph("Testgraph");
        testGraph3.addNode("v1");
        testGraph3.addNode("v2");
        testGraph3.addEdge("e1", "v1", "v2");
        testGraph3.addEdge("e2", "v1", "v1");

        assertFalse(GraphUtils.equals(testGraph1, testGraph2));
        assertFalse(GraphUtils.equals(testGraph2, testGraph1));
        assertFalse(GraphUtils.equals(testGraph1, testGraph3));
        assertFalse(GraphUtils.equals(testGraph3, testGraph1));
    }

    @Test
    public void equalsDifferentGraphWithDifferentNodes(){
        Graph testGraph1 = new DefaultGraph("Testgraph");
        testGraph1.addNode("v1");
        testGraph1.addNode("v2");
        testGraph1.addEdge("e1", "v1", "v2").addAttribute(GraphFormat.WEIGHT, 44);
        testGraph1.addEdge("e2", "v1", "v1");
        Graph testGraph2 = new DefaultGraph("Testgraph");
        testGraph2.addNode("v1");
        testGraph2.addNode("v2");
        testGraph2.addNode("v3");
        testGraph2.addEdge("e1", "v1", "v2").addAttribute(GraphFormat.WEIGHT, 43);
        testGraph2.addEdge("e2", "v1", "v1");

        assertFalse(GraphUtils.equals(testGraph1, testGraph2));
        assertFalse(GraphUtils.equals(testGraph2, testGraph1));
    }

    @Test
    public void equalsDifferentGraphWithDifferentEdges(){
        Graph testGraph1 = new DefaultGraph("Testgraph");
        testGraph1.addNode("v1");
        testGraph1.addNode("v2");
        testGraph1.addEdge("e1", "v1", "v2").addAttribute(GraphFormat.WEIGHT, 44);
        testGraph1.addEdge("e2", "v1", "v1");
        Graph testGraph2 = new DefaultGraph("Testgraph");
        testGraph2.addNode("v1");
        testGraph2.addNode("v2");
        testGraph2.addNode("v3");
        testGraph2.addEdge("e1", "v1", "v2").addAttribute(GraphFormat.WEIGHT, 43);

        assertFalse(GraphUtils.equals(testGraph1, testGraph2));
        assertFalse(GraphUtils.equals(testGraph2, testGraph1));
    }

    @Test
    public void equalsWithDifferentID(){
        Graph testGraph1 = new DefaultGraph("Testgraph");
        Graph testGraph2 = new DefaultGraph("Testgraph2");
        assertFalse(GraphUtils.equals(testGraph1, testGraph2));
        assertFalse(GraphUtils.equals(testGraph2, testGraph1));
    }

    @Test
    public void equalsWithNull(){
        Graph testGraph1 = new DefaultGraph("Testgraph");
        assertFalse(GraphUtils.equals(testGraph1, null));
        assertFalse(GraphUtils.equals(null, testGraph1));
        assertTrue(GraphUtils.equals(null, null));
    }

    @Test
    public void equalsDifferentClass(){
        Graph testGraph1 = new DefaultGraph("Testgraph");
        Graph testGraph2 = new MultiGraph("Multi");
        assertFalse(GraphUtils.equals(testGraph1, testGraph2));
    }


}



