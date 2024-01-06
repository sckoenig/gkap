package gkap.aufgabe03;

import gkap.aufgabe01.GraphUtils;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.MultiGraph;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Class that implements euler utility for generating and testing euler graphs.
 */
public class EulerUtils {

    private EulerUtils() {
        //utility
    }

    private static final Random RAND = new Random();

    /**
     * Generates an eulergraph, that can contain multiple edges and loops.
     *
     * @param name  name of the graph, must not be null or empty
     * @param nodes number of nodes, must be > 0
     * @param edges number of egdes, must be >= nodes
     * @return euler graph
     */
    public static Graph generateEulerianGraph(String name, int nodes, int edges) {
        if (nodes < 1 || edges < nodes || name == null || name.isEmpty()) throw new IllegalArgumentException();

        Graph eulerGraph = new MultiGraph(name);
        Map<Integer, Node> positions = new HashMap<>();
        List<Integer> possibleKs = IntStream.range(0, edges).boxed().collect(Collectors.toList());
        Collections.shuffle(possibleKs); //random k

        /* create nodes and fill positions map, so that every node is present */
        int k;
        Node node = null;
        for (int i = 0; i < nodes; i++) {
            node = eulerGraph.addNode(String.valueOf(i));
            k = possibleKs.get(i); // precond: edges >= nodes!
            positions.put(k, node);
        }

        /* choose starting node. if pos(0) not assigned, choose last node created */
        Node start = positions.get(0);
        if (start == null) start = node;

        /* build edges */
        Node current = start;
        Node neighbor;
        for (int i = 1; i < edges; i++) {
            /* choose neighbor at position i or random node if not assigned */
            neighbor = positions.containsKey(i) ? positions.get(i) : eulerGraph.getNode(RAND.nextInt(0, nodes));
            eulerGraph.addEdge(String.valueOf(i), current, neighbor);
            current = neighbor;
        }
        eulerGraph.addEdge(String.valueOf(edges), current, start); // add final edge back to startNode

        return eulerGraph;
    }

    /**
     * Checks whether the given graph is eulerian (connected, undirected, only even node degrees).
     *
     * @param graph graph to check
     * @return true, is eulerian, false otherwise
     */
    public static boolean isEulerianGraph(Graph graph) {
        if (graph == null) throw new IllegalArgumentException("Input must not be null!");
        return graph.getNodeSet().stream().allMatch(EulerUtils::hasEvenDegree) && GraphUtils.isConnected(graph) && GraphUtils.isUndirected(graph);
    }

    /**
     * Checks whether a node as an even degree.
     * Note: needed, because GraphStream's node.getDegree() does not count loops twice.
     *
     * @param node node
     * @return true, if degree is even
     */
    private static boolean hasEvenDegree(Node node) {
        int loops = 0;
        for (Edge edge : node.getEdgeSet()) {
            if (edge.isLoop()) loops++;
        }
        return (node.getDegree() + loops) % 2 == 0;
    }

    /**
     * Checks whether the given tour is an eulerian tour for the given graph.
     *
     * @param graph graph
     * @param tour  tour
     * @return true, is the tour is an eulerian tour for the graph, false otherwise
     */
    public static boolean isEulerianTour(Graph graph, Tour tour) {
        if (graph == null || tour == null) throw new IllegalArgumentException("Input cannot be null.");
        List<Edge> edges = tour.edges();
        int tourSize = edges.size();

        /* check edge count and duplicates */
        if (tourSize != graph.getEdgeCount()) return false;
        if (new HashSet<>(edges).size() != tourSize) return false;

        /* check if edges are in graph and edges are sequential */
        Node currentNode = tour.startingNode();
        Edge currentEdge;
        Edge edgeInGraph;
        for (int i = 0; i < tourSize; i++) {
            currentEdge = edges.get(i);

            edgeInGraph = graph.getEdge(currentEdge.getId());

            //edge in graph
            if (edgeInGraph == null) return false;
            if (edgeInGraph.getSourceNode() != currentEdge.getSourceNode() || edgeInGraph.getTargetNode()!= currentEdge.getTargetNode()) return false;

            //sequential
            currentNode = currentEdge.getOpposite(currentNode);
            if (!sharingNode(currentEdge, edges.get((i + 1) % tourSize), currentNode)) return false;
        }
        return true;
    }

    /**
     * Checks if two edges share a specific node.
     *
     * @param edge0 first edge
     * @param edge1 second edge
     * @param node  node to check
     * @return true, if edges share the given node, false otherwise
     */
    private static boolean sharingNode(Edge edge0, Edge edge1, Node node) {
        return edge0.getOpposite(node) != null && edge1.getOpposite(node) != null;
    }

}
