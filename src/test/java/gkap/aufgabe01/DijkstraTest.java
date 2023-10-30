package gkap.aufgabe01;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.DefaultGraph;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

public class DijkstraTest {

    @Test
    public void testDijkstraSimple(){

        Graph simpleTestGraph = new DefaultGraph("simpleTestGraph");
        simpleTestGraph.addNode("v1").addAttribute("weight",1);
        simpleTestGraph.addNode("v2");
        simpleTestGraph.addNode("v3");
        simpleTestGraph.addEdge("e1","v1","v2");
        simpleTestGraph.addEdge("e2","v2","v3");

        List<String> expectedList = new ArrayList<>();
        expectedList.add("v1");
        expectedList.add("v2");
        expectedList.add("v3");

        Dijkstra testDij = new Dijkstra(simpleTestGraph,"v1");
        testDij.calculateShortestPaths();
        assertEquals(expectedList, testDij.getShortestPathTo("v3"));

    }

}
