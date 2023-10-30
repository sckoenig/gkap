package gkap.aufgabe01;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.DefaultGraph;
import org.graphstream.graph.implementations.MultiGraph;

import java.io.File;
import java.io.IOException;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reader for .grph files that follow the following format:
 * ("#directed:",name) | ("#undirected:",name) ;
 * node1[":"attr1],[{" "}"-"{" "}node2,[":"attr2],[" "{" "}"("edge")"],["::"weight]],{" "}";";
 */
public class GraphReader {

    private static final String GRAPH_HEADER = "#(undirected|directed):(.+)";
    private static final String GRAPH_LINE = "([\\p{L}\\d_]+)(:(\\d+))?" +  //node1[":"attr1]
                    "(\\s*-\\s*([\\p{L}\\d_]+)(:(\\d+))?)?" +               //[{" "}"-"{" "}node2,[":"attr2]
                    "(\\s+\\(([\\p{L}\\d_]+)\\))?(::(\\d+))?\\s*;?";        //[" "{" "}"("edge")"],["::"weight]],{" "}";"
    private static final String DELIMITER = ";(\\r\\n|\\n)";

    /* Pattern matcher groups for each attribute in a line */
    private static final int DIRACTION = 1;
    private static final int GRAPH_NAME = 2;
    private static final int NODE_START = 1;
    private static final int NODE_START_ATTR = 3;
    private static final int NODE_END = 5;
    private static final int NODE_END_ATTR = 7;
    private static final int EDGE_NAME = 9;
    private static final int EDGE_WEIGHT = 11;

    private static final int ATTR_DEFAULT = 0;
    private static final String ATTRIBUTE = "attribute";
    private static final String WEIGHT = "weight";
    private static final String LABEL = "ui.label";

    private final Pattern headerPattern;
    private final Pattern nodesPattern;
    private int idCounter;

    public GraphReader() {
        this.headerPattern = Pattern.compile(GRAPH_HEADER);
        this.nodesPattern = Pattern.compile(GRAPH_LINE);
        this.idCounter = 0;
    }

    /**
     * Returns a graphstream graph from a .grph file. On multiple edges between two nodes, only smallest cost edge remains.
     * Nodes are assigned default attribute of 0 if none is provided.
     * Egdes are assigned default weight of 0 and a unique id if none is provided.
     *
     * @param filepath path to .grph file
     * @return graphstream graph or null if file format is incorrect
     */
    public Graph readGraphFromFile(String filepath) {
        Matcher graphMatcher;
        Graph graph = null;
        boolean directed = false;

        File file = new File(filepath);
        try (Scanner scanner = new Scanner(file)) {
            scanner.useDelimiter(DELIMITER);

            /* read header */
            if (scanner.hasNext()) {
                String header = scanner.next();
                graphMatcher = headerPattern.matcher(header);
                if (graphMatcher.matches()) {
                    if (graphMatcher.group(DIRACTION).equals("directed")) {
                        graph = new MultiGraph(graphMatcher.group(GRAPH_NAME)); //for inverse edges
                        directed = true;
                    } else {
                        graph = new DefaultGraph(graphMatcher.group(GRAPH_NAME));
                    }
                }
            } else {
                System.out.println("Reading Graph file failed. Check format or file encoding (UTF-8 only).");
                return null; //TODO Format Exception
            }
            /* read lines */
            while (graph != null && scanner.hasNext()) {
                String line = scanner.next();
                graphMatcher = nodesPattern.matcher(line);
                if (graphMatcher.matches()) {
                    processGraphLine(graph, graphMatcher, directed);
                }
            }
        } catch (IOException e) {
            System.out.println("Problems with File. Check filepath.");
        }
        return graph;
    }

    /**
     * Adds matched data to the graph.
     *
     * @param graph graph
     * @param matcher matcher that matched data
     * @param directed whether the graph is directed or not
     */
    private void processGraphLine(Graph graph, Matcher matcher, boolean directed) {
        String node1 = matcher.group(NODE_START);
        String node1Attr = matcher.group(NODE_START_ATTR);
        String node2 = matcher.group(NODE_END);
        String node2Attr = matcher.group(NODE_END_ATTR);
        String edge = matcher.group(EDGE_NAME);
        String edgeWeight = matcher.group(EDGE_WEIGHT);

        Node startNode = addNode(graph, node1, node1Attr);

        if (node2 != null) {
            Node endNode = addNode(graph, node2, node2Attr);
            addEdge(graph, startNode, endNode, edge, edgeWeight, directed);
        }
    }

    /**
     * Adds a node to the graph. If its ID is already known, its not added.
     * @param graph graph to add
     * @param name name of the node, must be unique id
     * @param attribute node attribute
     * @return new added Node or the already existing node with that ID.
     */
    private Node addNode(Graph graph, String name, String attribute) {
        Node node = graph.getNode(name);

        if (node == null) {
            int attributeValue = attribute == null ? ATTR_DEFAULT : Integer.parseInt(attribute); //assign default value if null
            node = graph.addNode(name);
            node.setAttribute(ATTRIBUTE, attributeValue);
            node.setAttribute(LABEL, name); //for visual only
        }
        return node;
    }

    /**
     * Adds an edge between two nodes to the graph. Assigns a unique edge name if necessary. Assigns a default edge weight
     * of 0 if none is given. On multiple edges, only edge with smallest weight is kept.
     * @param graph graph to add
     * @param startNode edge's starting node
     * @param endNode edge's end node
     * @param edge edge name
     * @param edgeWeight edge weight string
     * @param directed whether edge is directed or not.
     */
    private void addEdge(Graph graph, Node startNode, Node endNode, String edge, String edgeWeight, boolean directed) {
        int edgeWeightValue = edgeWeight == null ? ATTR_DEFAULT : Integer.parseInt(edgeWeight);
        String edgeName = edge == null || graph.getEdge(edge) != null ? "edge" + idCounter++ : edge;

        Edge edgeInGraph;

        if (directed) {
            edgeInGraph = startNode.getLeavingEdgeSet().stream().filter(e -> e.getTargetNode().getId().equals(endNode.getId())).findAny().orElse(null);
        } else {
            edgeInGraph = startNode.getEdgeBetween(endNode);
        }

        if (edgeInGraph == null || edgeWeightValue < (int) edgeInGraph.getAttribute(WEIGHT)) { //keep smallest weight edge
            graph.removeEdge(edgeInGraph); //remove old edge if present
            Edge newEdge = graph.addEdge(edgeName, startNode, endNode, directed);
            newEdge.setAttribute(WEIGHT, edgeWeightValue);
            newEdge.setAttribute(LABEL, edgeName + ":" + edgeWeightValue); //for visual only
        }
    }

}