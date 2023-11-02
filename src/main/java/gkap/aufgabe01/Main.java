package gkap.aufgabe01;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.DefaultGraph;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        Graph graph = new DefaultGraph("simpleTestGraph");
        graph.addNode("v1");
        graph.addNode("v2");
        graph.addNode("v3");
        graph.addEdge("e1","v1","v2").addAttribute("weight",1);
        graph.addEdge("e2","v2","v3").addAttribute("weight",1);

        List<String> expectedList = new ArrayList<>();
        expectedList.add("v1");
        expectedList.add("v2");
        expectedList.add("v3");


        org.graphstream.algorithm.Dijkstra dijkstra = new org.graphstream.algorithm.Dijkstra(org.graphstream.algorithm.Dijkstra.Element.EDGE, null, "weight");
        dijkstra.init(graph);
        dijkstra.setSource(graph.getNode("v1"));
        dijkstra.compute();


        System.out.println(dijkstra.getPath(graph.getNode("v3")));

        gkap.aufgabe01.Dijkstra d = new gkap.aufgabe01.Dijkstra(graph, "v1");
        d.calculateShortestPaths();
        System.out.println(d.getShortestPathTo("v3"));
        System.out.println(d.getShortestPathCost("v3"));
    }

}
