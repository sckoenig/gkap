package gkap.aufgabe01;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.DefaultGraph;
import org.graphstream.graph.implementations.MultiGraph;

import java.io.*;
import java.nio.file.FileSystems;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility Class for .grph files that follow the following format:
 * ("#directed:",name) | ("#undirected:",name) ;
 * node1[":"attr1],[{" "}"-"{" "}node2,[":"attr2],[" "{" "}"("edge")"],["::"weight]],{" "}";";
 */
public class GraphFormat {

    private GraphFormat() {
        //utility
    }

    /* Pattern for .grph format */
    public static final String GRAPH_HEADER = "#(undirected|directed):(.+);";
    public static final String GRAPH_LINE = "([\\p{L}\\d_]+)(:(\\d+))?" +  //node1[":"attr1]
            "(\\s*-\\s*([\\p{L}\\d_]+)(:(\\d+))?)?" +               //[{" "}"-"{" "}node2,[":"attr2]
            "(\\s+\\(([\\p{L}\\d_]+)\\))?(::(\\d+))?\\s*;";        //[" "{" "}"("edge")"],["::"weight]],{" "}";"

    public static final Pattern headerPattern = Pattern.compile(GRAPH_HEADER);
    public static final Pattern nodesPattern = Pattern.compile(GRAPH_LINE);

    /* Pattern matcher groups for each attribute in a line */
    private static final int DIRECTION = 1;
    private static final int GRAPH_NAME = 2;
    private static final int NODE_START = 1;
    private static final int NODE_START_ATTR = 3;
    private static final int NODE_END = 5;
    private static final int NODE_END_ATTR = 7;
    private static final int EDGE_NAME = 9;
    private static final int EDGE_WEIGHT = 11;

    private static final int ATTR_DEFAULT = 0;
    public static final String ATTRIBUTE = "attribute";
    public static final String WEIGHT = "weight";
    private static final String LABEL = "ui.label";

    /**
     * Returns a graphstream graph from a .grph file. If simpleGraph is true, the graph is read as a simple graph
     * by ignoring loops and multiple edges (the smallest cost edge remains).
     * Nodes are assigned default attribute of 0 if none is provided.
     * Egdes are assigned default weight of 0 and a unique id if none is provided.
     *
     * @param filepath path to .grph file, must not be null or empty
     * @param simpleGraph true to read as simple graph, false otherwise
     * @return graph
     * @throws IOException on I/O Error
     */
    public static Graph readFromFile(String filepath, boolean simpleGraph) throws IOException {
        if (filepath == null || filepath.isEmpty()) {
            throw new IllegalArgumentException("Filepath must not be null or empty.");
        }
        Graph graph;
        File file = new File(filepath);
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            /* read header */
            String header = in.readLine();
            if (header == null) {
                throw new IllegalArgumentException("Reading Graph file failed. Check format.");
            }
            Matcher graphMatcher = headerPattern.matcher(header);
            if (!graphMatcher.matches()) {
                throw new IllegalArgumentException("Header does not match format.");
            }
            String name = graphMatcher.group(GRAPH_NAME);
            boolean directed = graphMatcher.group(DIRECTION).equals("directed");

            if (!simpleGraph) {
                graph = new MultiGraph(name);
            } else graph = new DefaultGraph(name);

            /* read lines */
            String line;
            while ((line = in.readLine()) != null) {
                graphMatcher = nodesPattern.matcher(line);
                if (graphMatcher.matches()) {
                    processGraphLine(graph, graphMatcher, directed, simpleGraph);
                }
            }
        }
        return graph;
    }

    /**
     * Adds a line of matched data to the graph.
     *
     * @param graph    graph
     * @param matcher  matcher that matched data
     * @param directed whether the graph is directed or not
     * @param simpleGraph whether the data should be processed as a simple graph or not
     */
    private static void processGraphLine(Graph graph, Matcher matcher, boolean directed, boolean simpleGraph) {
        String node1 = matcher.group(NODE_START);
        String node1Attr = matcher.group(NODE_START_ATTR);
        String node2 = matcher.group(NODE_END);
        String node2Attr = matcher.group(NODE_END_ATTR);
        String edge = matcher.group(EDGE_NAME);
        String edgeWeight = matcher.group(EDGE_WEIGHT);

        Node startNode = addNode(graph, node1, node1Attr);

        if (node2 != null) {
            Node endNode = addNode(graph, node2, node2Attr);
            addEdge(graph, startNode, endNode, edge, edgeWeight, directed, simpleGraph);
        }
    }

    /**
     * Adds a node to the graph. If its ID is already known, its not added.
     *
     * @param graph     graph to add
     * @param name      name of the node
     * @param attribute node attribute
     * @return new added Node or the already existing node with that ID.
     */
    private static Node addNode(Graph graph, String name, String attribute) {
        Node node = graph.getNode(name); //node already in graph?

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
     * of 0 if none is given. On multiple edges, only edge with the smallest weight is kept.
     *
     * @param graph      graph to add
     * @param startNode  edge's starting node
     * @param endNode    edge's end node
     * @param edge       edge name
     * @param edgeWeight edge weight string
     * @param directed   whether edge is directed or not.
     * @param simpleGraph whether the edge should be processed for simple graph or not
     */
    private static void addEdge(Graph graph, Node startNode, Node endNode, String edge, String edgeWeight, boolean directed, boolean simpleGraph) {
        /* assign default values if none are provided */
        int edgeWeightValue = edgeWeight == null ? ATTR_DEFAULT : Integer.parseInt(edgeWeight);
        String edgeName = edge == null || graph.getEdge(edge) != null ? "edge" + (graph.getEdgeCount() + 1) : edge;

        if (simpleGraph) {
            /* ignore loops */
            if (startNode.getId().equals(endNode.getId())) {
                return;
            }

            /* handle multiple edge, keep smallest weight */
            Edge edgeInGraph;
            if (directed){
                edgeInGraph = startNode.getLeavingEdgeSet().stream().filter(e -> e.getTargetNode().getId().equals(endNode.getId())).findAny().orElse(null);
            } else {
                edgeInGraph = startNode.getEdgeBetween(endNode);
            }
            if (edgeInGraph != null && edgeWeightValue >= (int) edgeInGraph.getAttribute(WEIGHT)) {
                return;
            } else if (edgeInGraph != null){
                graph.removeEdge(edgeInGraph.getId());
            }
        }

        Edge newEdge = graph.addEdge(edgeName, startNode, endNode, directed);
        newEdge.setAttribute(WEIGHT, edgeWeightValue);
        newEdge.setAttribute(LABEL, edgeName + ":" + edgeWeightValue); //for visual only
    }

    /**
     * Parses a given graph to the .grph format and writes it to file
     *
     * @param graph graph to be parsed, must not be null
     * @param filepath filepath to write the file to
     * @throws IOException on I/O Error
     */
    public static void writeToFile(Graph graph, String filepath) throws IOException,IllegalArgumentException {
        if (graph == null) throw new IllegalArgumentException();

        /* check direction */
        boolean directed = GraphUtils.isDirected(graph);
        boolean undirected = GraphUtils.isUndirected(graph);
        if (!directed && !undirected) throw new IllegalArgumentException(); //gemischter Graph

        String graphName = graph.getId();
        String direction = undirected ? "#undirected" : "#directed";
        StringBuilder stringBuilder = new StringBuilder();
        Set<Node> writtenNodes = new HashSet<>();

        /* header */
        stringBuilder.append(direction).append(":").append(graphName).append(";\n");

        /* parse all edges */
        graph.getEdgeSet().forEach(edge -> {
            Node start = edge.getSourceNode();
            Node end = edge.getTargetNode();
            writtenNodes.add(start);
            writtenNodes.add(end);

            writeNode(start, stringBuilder);
            stringBuilder.append("-");
            writeNode(end, stringBuilder);
            writeEdge(edge, stringBuilder);
            stringBuilder.append(";\n");
        });

        /* for nodes that have no edges */
        graph.getNodeSet().forEach(node -> {
            if (!writtenNodes.contains(node)) {
                writeNode(node, stringBuilder);
                stringBuilder.append(";\n");
            }
        });

        /* write graph to file */
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(graphName + ".grph"))) {
            writer.write(stringBuilder.toString());
        }
    }

    /**
     * Appends a given node to the stringbuilder.
     *
     * @param node          node to write
     * @param stringBuilder stringBuilder to write to
     */
    private static void writeNode(Node node, StringBuilder stringBuilder) {
        stringBuilder.append(node.getId());
        Object attribute = node.getAttribute(ATTRIBUTE);
        if (attribute != null) {
            stringBuilder.append(":").append(attribute);
        }
    }

    /**
     * Appends a given edge to the stringbuilder.
     *
     * @param edge          edge to write
     * @param stringBuilder stringBuilder to write to
     */
    private static void writeEdge(Edge edge, StringBuilder stringBuilder) {
        stringBuilder.append(" (").append(edge.getId()).append(")");
        Object weight = edge.getAttribute(WEIGHT);
        if (weight != null) {
            stringBuilder.append("::").append(weight);
        }
    }

}