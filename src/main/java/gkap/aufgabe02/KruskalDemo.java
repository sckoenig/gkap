package gkap.aufgabe02;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;

import java.util.List;

public class KruskalDemo {


    //TODO: für steigende n laufzeit messen -> Laufzeitdiagramm
    public static void main(String[] args) {
        System.setProperty("org.graphstream.ui.renderer", "org.graphstream.ui.j2dviewer.J2DGraphRenderer");
        Graph graph1 = GraphGenerator.createRandomGraph("graph1", 1000000, 1000000);
        System.out.println("Graph erstellt!");

        org.graphstream.algorithm.Kruskal kruskal = new org.graphstream.algorithm.Kruskal("ui.class", "intree", "notintree");

        kruskal.init(graph1);
        kruskal.compute();
        System.out.println(kruskal.getTreeWeight());

        Kruskal kruskal1 = new Kruskal(graph1);
        List<Edge> msf = kruskal1.findMinimumSpanningForest();
        for (Edge edge : msf) {
            edge.setAttribute("ui.style", "fill-color: red; size: 2px;");
        }
        System.out.println("Gesamtgewicht: " + kruskal1.getWeight());
        //graph1.display();
    }
}
