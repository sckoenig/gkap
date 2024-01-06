package gkap.aufgabe03;

import org.graphstream.graph.Graph;

/**
 * Implements to Hierholzer Algorithm to find an eulerian tour on an eulerian graph.
 */
public class Hierholzer {

    private final Graph graph;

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
        Tour r = new Tour(null, null); //TODO
        for (int i = 0; i < graph.getNodeSet().size(); i++) {
            System.out.println(" ");
        }
        return r;
    }

}
