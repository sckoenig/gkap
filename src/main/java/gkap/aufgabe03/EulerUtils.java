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
        List<Integer> p = IntStream.range(1, edges + 1).boxed().collect(Collectors.toList());
        Collections.shuffle(p); //random k

        /* create nodes and fill positions map, so that every node is present */
        int k;
        Node node = null;
        for (int i = 1; i <= nodes; i++) {
            node = eulerGraph.addNode(String.valueOf(i));
            k = p.get(i);
            positions.put(k, node);
        }
        /* choose starting node. if pos(1) not assigned, choose last node created */
        Node start = positions.get(1);
        if (start == null) start = node;

        /* build edges */
        Node current = start;
        Node neighbor;
        for (int i = 2; i <= edges; i++) {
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
        return (graph.getNodeSet().stream().allMatch(node -> node.getDegree() % 2 == 0) && GraphUtils.isConnected(graph) && GraphUtils.isUndirected(graph));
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
        for (int i = 0; i < tourSize; i++) {
            currentEdge = edges.get(i);
            if (!graph.getEdgeSet().contains(currentEdge)) return false; //edge in graph
            currentNode = currentEdge.getOpposite(currentNode);
            if (!sharingNode(currentEdge, edges.get((i+1)%tourSize), currentNode)) return false; //sequential
        }
        return true;
    }

    /**
     * Checks if two edges share a specific node.
     * @param edge0 first edge
     * @param edge1 second edge
     * @param node node to check
     * @return true, if edges share the given node, false otherwise
     */
    private static boolean sharingNode(Edge edge0, Edge edge1, Node node) {
        return edge0.getOpposite(node) != null && edge1.getOpposite(node) != null;
    }

}
