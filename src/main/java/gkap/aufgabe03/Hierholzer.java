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
    private List<Edge> eulerTour;

    public Hierholzer(Graph graph) {
        if (!EulerUtils.isEulerianGraph(graph)) throw new IllegalArgumentException("Graph is not eulerian!");
        this.graph = graph;
    }

    /**
     * Returns an eulerian tour for the graph as a list of edges.
     *
     * @return tour with starting node and edges
     */
    public Tour getEulerianTour() {

        /* build first cycle */
        Node startNode = graph.getNode(0);
        this.eulerTour = buildCycle(startNode);

        /* build cycles and insert until no edges are left */
        List<Edge> currentCycle;
        Node currentCycleStart;
        int insertionIndex;

        while (!graph.getEdgeSet().isEmpty()) {
            currentCycleStart = findNewStartingNode();
            currentCycle = buildCycle(currentCycleStart);

            insertionIndex = findInsertPoint(currentCycleStart);
            eulerTour.addAll(insertionIndex, currentCycle);
        }

        /* add Edges back into graph */
        for (Edge edge : eulerTour) {
            graph.addEdge(edge.getId(), edge.getSourceNode().getId(), edge.getTargetNode().getId(), edge.isDirected());
        }

        return new Tour(startNode, eulerTour);
    }

    /**
     * Builds a cycle starting and ending on the given node.
     * @param node starting and ending node of the cycle
     * @return cycle as List of Edges
     */
    private List<Edge> buildCycle(Node node) {
        Node currentNode = node;
        Edge currentEdge;
        List<Edge> cycle = new ArrayList<>();

        do {
            currentEdge = currentNode.getEdge(0);
            cycle.add(graph.removeEdge(currentEdge)); // "ignore" visited edges
            currentNode = currentEdge.getOpposite(currentNode);
        } while (currentNode != node);

        return cycle;
    }

    /**
     * Finds a valid starting node for another cycle (first node from eulerTour with degree > 0)
     * @return node
     */
    private Node findNewStartingNode() {

        for (Edge edge : eulerTour) {
            if (edge.getSourceNode().getDegree() > 0) return edge.getSourceNode();
            if (edge.getTargetNode().getDegree() > 0) return edge.getTargetNode();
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
        Edge currentEdge;

        for (int i = 0; i < eulerTour.size(); i++) {
            currentEdge = eulerTour.get(i);
            if (currentEdge.getOpposite(startNode) != null && eulerTour.get((i + 1) % eulerTour.size()).getOpposite(startNode) == null)
                return i;
            if (currentEdge.getOpposite(startNode) != null) return i + 1;
            // k' = [a-f] [f-a] with startNode a
            // if k = ... v [a-b] [b-e] ... -> we know, node order must be: a-b-e, then v is insertpoint and we need index i
            // if k = ... [a-b] v [a-e] ... -> we know, node order must be: b-a-e, then v is insertpoint and we need index i+1
        }
        return 0;
    }
}
