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
     * @param name name of the graph, must not be null or empty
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
     * @param graph graph to check
     * @return true, is eulerian, false otherwise
     */
    public static boolean isEulerian(Graph graph) {
        return (graph.getNodeSet().stream().allMatch(node -> node.getDegree() % 2 == 0) && GraphUtils.isConnected(graph) && GraphUtils.isUndirected(graph));
    }

    /**
     * Checks whether the given tour is an eulerian tour for the given graph.
     * @param graph graph
     * @param tour tour
     * @return true, is the tour is an eulerian tour for the graph, false otherwise
     */
    public static boolean isEulerianTour(Graph graph, List<Edge> tour) {
        if (graph == null || tour == null) throw new IllegalArgumentException();

        //2: each edge of graph in tour
        if (tour.size() != graph.getEdgeCount()) return false;
        //3: each edge only once
        if (new HashSet<>(tour).size() != tour.size()) return false;

        //1+4: Start node == end node && edge0-edge1 share one node
        for (int i = 0; i < tour.size(); i++) {
           if (!shareNode(tour.get(i), tour.get(i+1 % tour.size()))) return false;
        }
        return true;
    }

    private static boolean shareNode(Edge edge0, Edge edge1){
        return edge0.getNode0() == edge1.getNode0() || edge0.getNode0() == edge1.getNode1() ||
                edge0.getNode1() == edge1.getNode1() || edge0.getNode1() == edge1.getNode0();
    }
}
