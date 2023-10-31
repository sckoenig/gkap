package gkap.aufgabe01;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.DefaultGraph;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.ui.view.Viewer;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class Utils {

    private static final String ATTRIBUTE = "attribute";

    /**
     * Parses a given graph to the .grph format and writes it to file
     *
     * @param graph given graph to be parsed
     */
    public static void writeToFile(Graph graph) {
        if (graph == null) throw new IllegalArgumentException();

        boolean directed = graph.getEdgeSet().stream().allMatch(Edge::isDirected);
        boolean undirected = graph.getEdgeSet().stream().noneMatch(Edge::isDirected);
        if (!directed && !undirected) throw new IllegalArgumentException(); //gemischter Graph


        String graphName = graph.getId();
        StringBuilder stringBuilder = new StringBuilder();

        String isDirected = directed ? "#directed" : "#undirected";

        //parse GraphStream graph to .grph format
        stringBuilder.append(isDirected + ":" + graphName + "_Out;\n");
        graph.getEdgeSet().forEach(edge -> {
            Node start = edge.getSourceNode();
            Node end = edge.getTargetNode();
            writeNode(start, stringBuilder);
            stringBuilder.append("-");
            writeNode(end, stringBuilder);

            stringBuilder.append(" (" + edge.getId() + ")");

            Integer weight = edge.getAttribute("weight");
            if(weight!=null){
                stringBuilder.append("::" + weight);
            }
            stringBuilder.append(";\n");

        });

        // write graph to file
        try (FileWriter writer = new FileWriter(new File("src/main/resources/output/" + graphName + ".grph"))) {
            writer.write(stringBuilder.toString());
            System.out.println("Graph has been written successfully to file.");
        } catch (IOException e) {
            System.out.println("Something went wrong writing the file");
        }
    }

    private static void writeNode(Node node, StringBuilder stringBuilder){
        String attribute = node.getAttribute(ATTRIBUTE);
        stringBuilder.append(node.getId());
        if (attribute != null) {
            stringBuilder.append(":");
            stringBuilder.append(attribute);
        }

    }

    public static void main(String[] args) throws IOException {
        System.setProperty("org.graphstream.ui", "swing");

        Graph graph = new MultiGraph("graph02");
        graph.addNode("a");
        graph.addNode("b");
//        graph.addNode("c");
//        graph.addNode("d");
//        graph.addNode("e");
//        graph.addNode("f");
//        graph.addNode("g");
//        graph.addNode("h");
//        graph.addNode("i");
//        graph.addNode("j");
//        graph.addNode("k");
//        graph.addNode("l");


        Edge e1 = graph.addEdge("ab", "a", "b", false);
        e1.setAttribute("weight", 0);
        Edge e2 = graph.addEdge("ac", "a", "b", false);
        e2.setAttribute("weight", 17);
        Edge e3 = graph.addEdge("ak", "a", "a", false);
        e3.setAttribute("weight", 0);
        Edge e4 = graph.addEdge("bd", "b", "a", false);
//        e4.setAttribute("weight", 0);
//        Edge e5 = graph.addEdge("be", "b", "e", true);
//        e5.setAttribute("weight", 29);
//        Edge e6 = graph.addEdge("bj", "b", "j", true);
//        e6.setAttribute("weight", 0);
//        Edge e7 = graph.addEdge("bk", "b", "k", true);
//        e7.setAttribute("weight", 0);
//        Edge e8 = graph.addEdge("bl", "b", "l", true);
//        e8.setAttribute("weight", 0);
//        Edge e9 = graph.addEdge("cd", "c", "d", true);
//        e9.setAttribute("weight", 0);
//        Edge e10 = graph.addEdge("cl", "c", "l", true);
//        e10.setAttribute("weight", 0);
//        Edge e11 = graph.addEdge("da", "d", "a", true);
//        e11.setAttribute("weight", 0);
//        Edge e12 = graph.addEdge("de", "d", "e", true);
//        e12.setAttribute("weight", 0);
//        Edge e13 = graph.addEdge("dk", "d", "k", true);
//        e13.setAttribute("weight", 0);
//        Edge e14 = graph.addEdge("ec", "e", "c", true);
//        e14.setAttribute("weight", 0);
//        Edge e15 = graph.addEdge("ee", "e", "e", true);
//        e15.setAttribute("weight", 0);
//        Edge e16 = graph.addEdge("ef", "e", "f", true);
//        e16.setAttribute("weight", 0);
//        Edge e17 = graph.addEdge("fc", "f", "c", true);
//        e17.setAttribute("weight", 0);
//        Edge e18 = graph.addEdge("fg", "f", "g", true);
//        e18.setAttribute("weight", 0);
//        Edge e19 = graph.addEdge("gg", "g", "g", true);
//        e19.setAttribute("weight", 0);
//        Edge e20 = graph.addEdge("ge", "g", "e", true);
//        e20.setAttribute("weight", 0);
//        Edge e21 = graph.addEdge("gb", "g", "b", true);
//        e21.setAttribute("weight", 0);
//        Edge e22 = graph.addEdge("gd", "g", "d", true);
//        e22.setAttribute("weight", 0);
//        Edge e23 = graph.addEdge("hb", "h", "b", true);
//        e23.setAttribute("weight", 0);
//        Edge e24 = graph.addEdge("hc", "h", "c", true);
//        e24.setAttribute("weight", 0);
//        Edge e25 = graph.addEdge("ia", "i", "a", true);
//        e25.setAttribute("weight", 0);
//        Edge e26 = graph.addEdge("ic", "i", "c", true);
//        e26.setAttribute("weight", 0);
//        Edge e27 = graph.addEdge("ii", "i", "i", true);
//        e27.setAttribute("weight", 0);
//        Edge e28 = graph.addEdge("jk", "j", "k", true);
//        e28.setAttribute("weight", 0);
//        Edge e29 = graph.addEdge("jc", "j", "c", true);
//        e29.setAttribute("weight", 0);
//        Edge e30 = graph.addEdge("ja", "j", "a", true);
//        e30.setAttribute("weight", 0);
//        Edge e31 = graph.addEdge("kc", "k", "c", true);
//        e31.setAttribute("weight", 0);
//        Edge e32 = graph.addEdge("kg", "k", "g", true);
//        e32.setAttribute("weight", 0);
//        Edge e33 = graph.addEdge("la", "l", "a", true);
//        e33.setAttribute("weight", 0);
//        Edge e34 = graph.addEdge("lf", "l", "f", true);
//        e34.setAttribute("weight", 0);
//        Edge e35 = graph.addEdge("lh", "l", "h", true);
//        e35.setAttribute("weight", 0);

        Viewer viewer = graph.display();

        writeToFile(graph);
    }
}
