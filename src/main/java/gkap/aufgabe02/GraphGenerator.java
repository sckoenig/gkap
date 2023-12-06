package gkap.aufgabe02;

import gkap.aufgabe01.GraphFormat;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;

import java.util.Random;

/**
 * Utility Class for random graph generation.
 */
public class GraphGenerator {

    private GraphGenerator() {
        //utility
    }
    private static final int MIN_WEIGHT = 1;
    private static final Random RAND = new Random();
    private static final String EDGE = "edge";
    private static final String NODE = "v";

    /**
     * Creates a random graph, that can be unconnected or connected and can contain multiple edges and loops.
     *
     * @param graphName name of the graph, must not be null or empty
     * @param nodeCount number of nodes, must be 1 or higher
     * @param edgeCount number of edges, must be 0 or higher
     * @return random graph
     */
    public static Graph createRandomGraph(String graphName, int nodeCount, int edgeCount) {
        if (isInvalid(graphName, nodeCount, edgeCount)) throw new IllegalArgumentException();

        Graph graph = new MultiGraph(graphName);
        int maxWeight = edgeCount != 0 ? Integer.MAX_VALUE / edgeCount : Integer.MAX_VALUE; //prevent integer overflow

        /* add nodes */
        for (int id = 0; id < nodeCount; id++) {
            graph.addNode(NODE + id);
        }
        /* add edges to random nodes */
        String node1;
        String node2;
        for (int edgeId = 0; edgeId < edgeCount; edgeId++) {
            node1 = NODE + RAND.nextInt(nodeCount);
            node2 = NODE + RAND.nextInt(nodeCount);
            graph.addEdge(EDGE + edgeId, node1, node2).setAttribute(GraphFormat.WEIGHT, RAND.nextInt( MIN_WEIGHT, maxWeight));
        }
        return graph;
    }

    /**
     * Creates a random graph, that is connected and can contain multiple edges and loops.
     *
     * @param graphName name of the graph, must not be null or empty
     * @param nodeCount number of nodes, must be 1 or higher
     * @param edgeCount number of edges, must be >=0 and >= nodeCount-1
     * @return random graph
     */
    public static Graph createRandomConnectedGraph(String graphName, int nodeCount, int edgeCount) {
        if (isInvalid(graphName, nodeCount, edgeCount) || edgeCount < (nodeCount - 1))
            throw new IllegalArgumentException();

        int nextEdgeId = 0;
        Graph graph = new MultiGraph(graphName);
        int maxWeight = edgeCount != 0 ? Integer.MAX_VALUE / edgeCount : Integer.MAX_VALUE; //prevent integer overflow

        /* Connect each node to an existing node */
        String node;
        String neighbor = graph.addNode(NODE + 0).getId();
        for (int id = 1; id < nodeCount; id++) {
            node = graph.addNode(NODE + id).getId();
            graph.addEdge(EDGE + nextEdgeId, neighbor, node).setAttribute(GraphFormat.WEIGHT, RAND.nextInt(MIN_WEIGHT, maxWeight));
            neighbor = NODE + RAND.nextInt(0, id);
            nextEdgeId++;
        }
        /* Add more edges to random nodes if edgeCount >= nodeCount */
        for (; nextEdgeId < edgeCount; nextEdgeId++) {
            node = NODE + RAND.nextInt(nodeCount);
            neighbor = NODE + RAND.nextInt(nodeCount);
            graph.addEdge(EDGE + nextEdgeId, node, neighbor).setAttribute(GraphFormat.WEIGHT, RAND.nextInt(MIN_WEIGHT, maxWeight));
        }
        return graph;
    }

    private static boolean isInvalid(String graphName, int nodeCount, int edgeCount) {
        return nodeCount < 1 || edgeCount < 0 || graphName == null || graphName.isEmpty();
    }

}
