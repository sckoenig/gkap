package gkap.aufgabe03;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;

import java.util.LinkedList;
import java.util.List;

/**
 * Implements to Hierholzer Algorithm to find an eulerian tour on an eulerian graph.
 */
public class Hierholzer {

    private final Graph graph;

    public Hierholzer(Graph graph) {
        if (!EulerUtils.isEulerian(graph)) throw new IllegalArgumentException();
        this.graph = graph;
    }

    /**
     * Returns an eulerian tour for the graph as a list of edges.
     * @return list of edges
     */
    public List<Edge> getEulerianTour(){
        return new LinkedList<>();
    }

}
