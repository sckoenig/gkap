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
    private List<Edge> k;

    public Hierholzer(Graph graph) {
        if (!EulerUtils.isEulerianGraph(graph)) throw new IllegalArgumentException("Graph is not eulerian!");
        this.graph = graph;
    }


    private List<Edge> buildCycleFrom(Node startNode, Graph graph) {
        Node currentNode = startNode;
        Edge currentEdge;
        List<Edge> cycle = new ArrayList<>();

        do {
            currentEdge = currentNode.getEdge(0);
            cycle.add(graph.removeEdge(currentEdge));

            currentNode = currentEdge.getOpposite(currentNode);

        } while (currentNode != startNode);

        return cycle;
    }

    private Node findNewStartingNode() {

        for (Edge edge : k) {
            if (edge.getSourceNode().getDegree() > 0) return edge.getSourceNode();
            if (edge.getTargetNode().getDegree() > 0) return edge.getTargetNode();
        }
        return null;
    }

    /**
     * Returns an eulerian tour for the graph as a list of edges.
     *
     * @return tour with starting node and edges
     */
    public Tour getEulerianTour() {

        Node startNode = graph.getNode(0);
        this.k = buildCycleFrom(startNode, graph);
        List<Edge> kStrich;

        Node newStartNode;

        while (!graph.getEdgeSet().isEmpty()) {

            newStartNode = findNewStartingNode();
            kStrich = buildCycleFrom(newStartNode, graph);

            int index = findInsertPoint(newStartNode, k);
            k.addAll(index, kStrich);
        }

        for (Edge edge : k) {
            graph.addEdge(edge.getId(), (Node) edge.getSourceNode(), edge.getTargetNode(), false);
        }

        return new Tour(startNode, k);
    }

    private int findInsertPoint(Node newStartNode, List<Edge> k) {

        Edge currentEdge;
        for (int i = 0; i < k.size(); i++) {
            currentEdge = k.get(i);
            if (currentEdge.getOpposite(newStartNode) != null && k.get((i + 1) % k.size()).getOpposite(newStartNode) == null)
                return i;
            if (currentEdge.getOpposite(newStartNode) != null) return i + 1;
            // k' = [a-f] [f-a] with startNode a
            // if k = ... v [a-b] [b-e] ... -> we know, node order must be: a-b-e, then v is insertpoint and we need index i
            // if k = ... [a-b] v [a-e] ... -> we know, node order must be: b-a-e, then v is insertpoint and we need index i+1
        }

        return 0;
    }
}
