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

        Graph result = new MultiGraph(name);
        Map<Integer, Node> positions = new HashMap<>();
        List<Integer> p = IntStream.range(1, edges + 1).boxed().collect(Collectors.toList());
        Collections.shuffle(p);

        /* fill positions map, so that every node is present */
        int k;
        Node node = null;
        for (int i = 1; i <= nodes; i++) {
            node = result.addNode(String.valueOf(i)); // build V
            k = p.get(i);
            positions.put(k, node);
        }

        /* build edges */
        Node start = positions.get(1);
        if (start == null) start = node;

        Node current = start;
        Node neighbor;
        for (int i = 1; i < edges; i++) {

            if (!positions.containsKey(i)) {
                neighbor = result.getNode(RAND.nextInt(0, nodes));
            } else neighbor = positions.get(i);

            result.addEdge(String.valueOf(i), current, neighbor);
            current = neighbor;
        }
        result.addEdge(String.valueOf(edges), current, start); //final edge back to startNode

        return result;
    }

    /**
     * Checks whether the given graph is eulerian (connected, undirected, only even node degrees).
     *
     * @param graph graph to check
     * @return true, is eulerian, false otherwise
     */
    public static boolean isEulerian(Graph graph) {
        return (graph.getNodeSet().stream().allMatch(node -> node.getDegree() % 2 == 0) && GraphUtils.isConnected(graph) && GraphUtils.isUndirected(graph));
    }

    /**
     * Checks whether the given tour is an eulerian tour for the given graph.
     *
     * @param graph graph
     * @param tour  tour
     * @return true, is the tour is an eulerian tour for the graph, false otherwise
     */
    public static boolean isEulerianTour(Graph graph, List<Edge> tour) {
        if (graph == null || tour == null) throw new IllegalArgumentException("Preconditions unfulfilled");
        int tourSize = tour.size();

        if (tourSize != graph.getEdgeCount()) return false; // each edge of graph in tour
        if (new HashSet<>(tour).size() != tourSize) return false; // each edge only once

        // egdes are in graph & sequential
        Node currentNode = getSharingNode(tour.get(0), tour.get(tourSize-1));
        Edge currentEdge;
        for (int i = 0; i < tourSize; i++) {
            currentEdge = tour.get(i);
            if (!graph.getEdgeSet().contains(currentEdge)) return false; //egdes are in graph
            currentNode = currentEdge.getOpposite(currentNode);
            if (!sharingNode(currentEdge, tour.get((i+1)%tourSize), currentNode)) return false; //sequential
        }
        return true;
    }

    private static boolean sharingNode(Edge edge0, Edge edge1, Node node) {
        return edge0.getOpposite(node) != null && edge1.getOpposite(node) != null;
    }

    private static Node getSharingNode(Edge edge0, Edge edge1){
        if (sharingNode(edge0, edge1, edge0.getSourceNode())){
            return edge0.getSourceNode();
        }
        if (sharingNode(edge0, edge1, edge0.getTargetNode())){
            return edge0.getTargetNode();
        }
        return null;
    }
}
