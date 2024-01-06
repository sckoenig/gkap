package gkap.aufgabe03;

import org.graphstream.algorithm.Toolkit;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.Graphs;

import java.util.*;

/**
 * Implements to Hierholzer Algorithm to find an eulerian tour on an eulerian graph.
 */
public class Hierholzer {

    private final Graph graph;

    public Hierholzer(Graph graph) {
        if (!EulerUtils.isEulerianGraph(graph)) throw new IllegalArgumentException("Graph is not eulerian!");
        this.graph = graph;
    }


    private List<Edge> buildCycleFrom(Node startNode, Graph clone){
        Node currentNode = startNode;
        Edge currentEdge;
        List<Edge> k = new ArrayList<>();

        do {
            currentEdge = currentNode.getEdge(0);
            k.add(currentEdge);
            clone.removeEdge(currentEdge); //TODO: geht vllt besser

            currentNode = currentEdge.getOpposite(currentNode);

        } while (currentNode != startNode);

        return k;
    }

    /**
     * Returns an eulerian tour for the graph as a list of edges.
     *
     * @return tour with starting node and edges
     */
    public Tour getEulerianTour() {
       Graph clone = Graphs.clone(this.graph);
        // beliebiger startknoten
        Node startNode = clone.getNode(0);
        List<Edge> k = buildCycleFrom(startNode, clone);
        List<Edge> k_strich;

        while (!clone.getEdgeSet().isEmpty()){

            Edge newStartNodeEdge = k.stream().filter(e -> e.getTargetNode().getDegree() > 0 || e.getSourceNode().getDegree() > 0 ).findFirst().orElse(null);
            Node newStartNode = newStartNodeEdge.getSourceNode().getDegree() > 0 ? newStartNodeEdge.getSourceNode() : newStartNodeEdge.getTargetNode();

            k_strich = buildCycleFrom(newStartNode, clone);

           int index = findInsertPoint(newStartNode, startNode, k);
            k.addAll(index, k_strich);
        }

        return new Tour(startNode, k); //TODO
    }


    private int findInsertPoint(Node newStartNode, Node startNode, List<Edge> k){

        Edge currentEdge;
        for (int i = 0; i < k.size(); i++) {
            currentEdge = k.get(i);
            if (currentEdge.getOpposite(newStartNode) != null && k.get((i+1)%k.size()).getOpposite(newStartNode)==null) return i;
            if (currentEdge.getOpposite(newStartNode) != null) return i+1;
            // k' = [a-f] [f-a], startNode = a;
            // if k = ... v [a-b] [b-e] ... -> we know, node order must be: a-b-e, then v is insertpoint and we need index i
            // if k = ... [a-b] v [a-e] ... -> we know, node order must be: b-a-e, then v is insertpoint and we need index i+1
        }

        return 0;
    }
}
