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
    private final List<Node> nodesWithDegreeBiggerZero;

    public Hierholzer(Graph graph) {
        this.nodesWithDegreeBiggerZero = new LinkedList<>();
        if (!EulerUtils.isEulerianGraph(graph)) throw new IllegalArgumentException("Graph is not eulerian!");
        this.graph = graph;
    }


    private List<Edge> buildCycleFrom(Node startNode){
        Node currentNode = startNode;
        Edge currentEdge;
        List<Edge> k = new ArrayList<>();
        System.out.println(startNode.getId() + " " + startNode.getDegree());
        if (currentNode.getDegree() > 1) nodesWithDegreeBiggerZero.add(currentNode);
        do {
            currentEdge = currentNode.getEdge(0);
            k.add(currentEdge);

            graph.removeEdge(currentEdge); //TODO: geht vllt besser

            currentNode = currentEdge.getOpposite(currentNode);
            if (currentNode.getDegree() > 0) {
                System.out.println("added "+currentNode.getId() + " mit degree " +currentNode.getDegree());
                nodesWithDegreeBiggerZero.add(currentNode);
            }
        } while (currentNode != startNode);

        return k;
    }

    /**
     * Returns an eulerian tour for the graph as a list of edges.
     *
     * @return tour with starting node and edges
     */
    public Tour getEulerianTour() {
        int[][] adj = new int[graph.getNodeSet().size()][graph.getNodeSet().size()];
        Toolkit.fillAdjacencyMatrix(graph, adj);

        // beliebiger startknoten
        Node startNode = graph.getNode(0);
        List<Edge> k = buildCycleFrom(startNode);
        List<Edge> k_strich;

        while (!graph.getEdgeSet().isEmpty()){

            Node newStartNode = nodesWithDegreeBiggerZero.remove(0);
            k_strich = buildCycleFrom(newStartNode);

            //insert k' into k

            int index = k.indexOf(k.stream().filter(e -> e.getNode1() == newStartNode || e.getNode0() == newStartNode).findFirst().orElse(null));
            k.addAll(index+1, k_strich);
        }

        for (int i = 0; i < k.size(); i++) {
            Node s = k.get(i).getSourceNode();
            Node t = k.get(i).getTargetNode();
            graph.addEdge(String.valueOf(i), s, t);
        }

        return new Tour(startNode, k); //TODO
    }

}
