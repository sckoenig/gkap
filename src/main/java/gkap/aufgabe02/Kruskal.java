package gkap.aufgabe02;

import gkap.aufgabe01.GraphFormat;
import gkap.aufgabe01.GraphUtils;
import org.graphstream.algorithm.util.DisjointSets;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Implements the Kruskal Algorithm to find the Minimum Spanning Forest on a given Graph.
 */
public class Kruskal {

    private int weight;
    private final List<Edge> edges;

    private final Graph graph;

    public Kruskal(Graph graph) {
        checkPreconditions(graph);

        this.graph = graph;
        this.edges = new ArrayList<>();
    }

    /**
     * Calculates the Minimum Spanning Forest for this Graph.
     * @return Edges of the MSF
     */
    public List<Edge> findMinimumSpanningForest() {
        /* sort edges by weight */
        List<Edge> sortedEdges = new ArrayList<>(graph.getEdgeSet());
        sortedEdges.sort(Comparator.comparingInt(e -> e.getAttribute(GraphFormat.WEIGHT)));

        /* build minimum spanning forest */
        DisjointSets<Node> disjointSets = new DisjointSets<>();
        for (Node node : graph.getNodeSet()) {
            disjointSets.add(node); // MAKE-SET(v)
        }
        for (Edge edge : sortedEdges) {
            //note: more efficient to stop when we have nodeCount-1 edges
            Node node0 = edge.getNode0();
            Node node1 = edge.getNode1();
            if (!disjointSets.inSameSet(node0, node1)) { // FIND-SET(u) != FIND-SET(v)
                edges.add(edge); // EF := EF ∪ e_i
                weight = weight + (int) edge.getAttribute(GraphFormat.WEIGHT);
                disjointSets.union(node0, node1); // UNION(v,u)
            }
        }
        return edges;
    }

    /**
     * Returns the Weight of the Minimum Spanning Tree.
     * @return weight
     */
    public int getWeight() {
        return weight;
    }

    /**
     * Checks the preconditions for the Kruskal Algorithm.
     * @param graph graph to run Kruskal on
     */
    private void checkPreconditions(Graph graph) {
        if (GraphUtils.isDirected(graph) || GraphUtils.hasNoEdgeWeight(graph))
            throw new IllegalArgumentException("Preconditions unfulfilled");
    }

}
