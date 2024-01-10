package gkap.aufgabe03;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;

import java.util.*;

/**
 * Implements to Hierholzer Algorithm to find an eulerian tour on an eulerian graph.
 */
public class Hierholzer {

    private final Graph graph;
    private Node startNode;
    private List<Edge> eulerTour;
    private final Map<Node, List<Edge>> nodeUnvisitedEdgesMap; // Track which edges per Node have not been visited

    public Hierholzer(Graph graph) {
        if (!EulerUtils.isEulerianGraph(graph)) throw new IllegalArgumentException("Graph is not eulerian!");

        this.graph = graph;
        this.nodeUnvisitedEdgesMap = new HashMap<>();
    }

    /**
     * Returns an eulerian tour for the graph as a tour containing edge list and start node.
     *
     * @return tour with starting node and edges
     */
    public Tour getEulerianTour() {

        /* initialize unvisited Edges map */
        for (Node node : graph.getNodeSet()) {
            nodeUnvisitedEdgesMap.put(node, new LinkedList<>(node.getEdgeSet())); //LinkedList for efficient deletion
        }

        /* build first cycle that will later be euler tour */
        this.startNode = graph.getNode(0);
        this.eulerTour = buildCycle(startNode);

        /* build cycles and insert until no edges are left */
        List<Edge> currentCycle;
        Node currentCycleStart;
        int insertionIndex;

        while (eulerTour.size() != graph.getEdgeCount()) {
            /* build a new cycle */
            currentCycleStart = findNewStartingNode();
            currentCycle = buildCycle(currentCycleStart);

            /* insert new cycle at correct position */
            insertionIndex = findInsertPoint(currentCycleStart);
            eulerTour.addAll(insertionIndex, currentCycle);
        }
        return new Tour(startNode, eulerTour);
    }

    /**
     * Builds a cycle starting and ending on the given node.
     *
     * @param startEndNode starting and ending node of the cycle
     * @return cycle as List of Edges
     */
    private List<Edge> buildCycle(Node startEndNode) {
        Node currentNode = startEndNode;
        Edge currentEdge;
        List<Edge> cycle = new ArrayList<>();

        do {
            /* find next unvisited edge of current node. Edge has to be deleted from source AND target node list */
            currentEdge = nodeUnvisitedEdgesMap.get(currentNode).remove(0); // 0: choose "random" edge
            nodeUnvisitedEdgesMap.get(currentEdge.getOpposite(currentNode)).remove(currentEdge);

            cycle.add(currentEdge);
            currentNode = currentEdge.getOpposite(currentNode);
        } while (currentNode != startEndNode);

        return cycle;
    }

    /**
     * Finds a valid starting node for another cycle (first node from eulerTour with degree > 0)
     *
     * @return node
     */
    private Node findNewStartingNode() {

        for (Edge edge : eulerTour) {
            if (!nodeUnvisitedEdgesMap.get(edge.getSourceNode()).isEmpty()) return edge.getSourceNode();
            if (!nodeUnvisitedEdgesMap.get(edge.getTargetNode()).isEmpty()) return edge.getTargetNode();
        }
        /* at this point in the algorithm there MUST be a valid starting node, if none is found, something is wrong.*/
        throw new IllegalStateException("No starting Node was found.");
    }

    /**
     * Finds the correct insertion point for a cycle in the euler tour.
     *
     * @param startNode the cycle's starting node
     * @return insertion point index in euler tour
     */
    private int findInsertPoint(Node startNode) {
        /* insertion point:
           k' = [a-f] [f-a] with startNode a
           1) k = v [a-b] [b-e] ... -> we know, node order must be: a-b-e, then v is insertpoint and we need index 0 (start)
           2) k = ... [a-b] v [a-e] ... -> we know, node order must be: b-a-e, then v is insertpoint and we need index i+1 */

        if (startNode != this.startNode){ //case 2)
            int tourSize = eulerTour.size();
            Edge currentEdge;
            Edge nextEdge;
            for (int i = 0; i < tourSize; i++) {
                currentEdge = eulerTour.get(i);
                nextEdge = eulerTour.get((i + 1) % tourSize);
                if (currentEdge.getOpposite(startNode) != null && nextEdge.getOpposite(startNode) != null) return i + 1;
            }
        }
        return 0; //case 1)
    }
}
