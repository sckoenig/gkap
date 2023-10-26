package gkap.aufgabe01;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.Path;
import org.graphstream.graph.implementations.*;
import org.graphstream.ui.view.Viewer;

import java.io.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Testing {


    private static int DIRACTION = 1;
    private static int GRAPH_NAME = 2;
    private static int NODE_START = 1;
    private static int NODE_START_ATTR = 3;
    private static int NODE_END = 5;
    private static int NODE_END_ATTR = 7;
    private static int EDGE_NAME = 9;
    private static int EDGE_WEIGHT = 11;


    public static String NODE_PATTERN = "[a-zA-Z0-9]+";
    public static String GRAPH_FORMAT_HEADER = "#(undirected|directed):(.+)";
    //public static String GRAPH_FORMAT_NODES = "([a-zA-Z0-9]*)(:[0-9]*)?\\s{0,1}-\\s{0,1}(a-zA-Z0-9]*)?(:[0-9]*)?\\s{1,2}(a-zA-Z0-9]*)?;?";
    public static String GRAPH_FORMAT_NODES = "([a-zA-Z0-9]+)(:([0-9]+))?(\\s{0,1}-\\s{0,1}([a-zA-Z0-9]+)(:([0-9]+))?)?(\\s{1,2}\\(([a-zA-Z0-9]+)\\))?(::([0-9]+))?;?";


    //DefaultGraph = simple graph
    //Multigraph = multikanten möglich

    public static void main(String[] args) {
        System.setProperty("org.graphstream.ui", "swing");
        Graph graph = readGraphFromFile("test");
        Viewer v = graph.display(true);
    }

    public static Graph readGraphFromFile(String filepath) {
        Pattern headerPattern = Pattern.compile(GRAPH_FORMAT_HEADER);
        Pattern nodesPattern = Pattern.compile(GRAPH_FORMAT_NODES);
        Matcher graphMatcher;
        AbstractGraph graph = null;
        boolean directed = false;


        try (Scanner scanner = new Scanner(Testing.class.getClassLoader().getResourceAsStream(filepath))) {
            scanner.useDelimiter(";(\\r\\n|\\n)"); //plattformunabhängiger Zeilenumbruch

            if (scanner.hasNext()) {
                String header = scanner.next();
                System.out.println(header);
                graphMatcher = headerPattern.matcher(header);
                if (graphMatcher.matches()) {
                    System.out.println("DIRECTION: " + graphMatcher.group(DIRACTION));
                    if (graphMatcher.group(DIRACTION).equals("directed")) directed = true;
                    System.out.println("NAME: " + graphMatcher.group(GRAPH_NAME));
                    graph = new MultiGraph(graphMatcher.group(GRAPH_NAME));
                }
            }
            while (graph != null && scanner.hasNext() ) {
                String row = scanner.next();
                graphMatcher = nodesPattern.matcher(row);
                if (graphMatcher.matches()) {
                    addToGraph(graph, graphMatcher, directed);
                }
                System.out.println("-----------------------------------");
            }
        }
        return graph;


    }

    public static void addToGraph(AbstractGraph graph, Matcher matcher, boolean directed){
        int edgeID = 0;
        System.out.println("NODE1: " + matcher.group(NODE_START));
        System.out.println("NODE1_ATTR: "+matcher.group(NODE_START_ATTR));
        System.out.println("NODE2: " + matcher.group(NODE_END));
        System.out.println("NODE2_ATTR: "+matcher.group(NODE_END_ATTR));
        System.out.println("EDGENAME: "+matcher.group(EDGE_NAME));
        System.out.println("EDGEWEIGHT: "+matcher.group(EDGE_WEIGHT));

        String edgeName = matcher.group(EDGE_NAME) != null? matcher.group(EDGE_NAME) : "edge"+String.valueOf(edgeID);
        int edgeWeight = matcher.group(EDGE_WEIGHT) != null? Integer.valueOf(matcher.group(EDGE_WEIGHT)) : edgeID++;

        Node startNode = graph.getNode(matcher.group(NODE_START));
        if (startNode == null){
            Node node = graph.addNode(matcher.group(NODE_START));
            node.setAttribute("attribute", matcher.group(NODE_START_ATTR));
            node.setAttribute("ui.label", matcher.group(NODE_START));
        }

        Node endNode = graph.getNode(matcher.group(NODE_END));
        if (endNode == null){
            Node node = graph.addNode(matcher.group(NODE_END));
            node.setAttribute("attribute", matcher.group(NODE_END_ATTR));
            node.setAttribute("ui.label", matcher.group(NODE_END));
        }

        Edge edge = graph.getEdge(edgeName);
        if (edge == null){
            edge = graph.addEdge(edgeName,matcher.group(NODE_START), matcher.group(NODE_END), directed);
            edge.setAttribute("weight", edgeWeight);
           edge.setAttribute("ui.label", edgeName+":"+edgeWeight);
        }

    }
}
