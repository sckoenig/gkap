package gkap.aufgabe01;

import org.graphstream.algorithm.ConnectedComponents;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;


import java.util.List;

import static gkap.aufgabe01.GraphFormat.WEIGHT;

/**
 * Utility Class that implements methods to characterize graphs.
 */
public class GraphUtils {

    private GraphUtils() {
        //utility
    }

    public static boolean isDirected(Graph graph){
        return graph.getEdgeSet().stream().allMatch(Edge::isDirected);
    }

    public static boolean isUndirected(Graph graph){
        return graph.getEdgeSet().stream().noneMatch(Edge::isDirected);
    }

    /**
     * Checks if there is more than one connected component in the graph.
     * @return true, if only one component, false otherwise
     */
    public static boolean isConnected(Graph graph){
        ConnectedComponents cc = new ConnectedComponents(); //Algorithm that computes connected components for a given graph
        cc.init(graph);
        cc.compute();

        boolean result = cc.getConnectedComponentsCount() == 1;
        cc.terminate();

        return result;
    }

    /**
     * Checks if the given graph contains loop.
     * @return true, if loops are found, false otherwise
     */
    public static boolean containsLoops(Graph graph){
        // Streams all edges and compares the source and target node. if they are equal, a loop is found. if number of found loops is greater 0, return true.
        return graph.getEdgeSet().stream().anyMatch(e -> e.getSourceNode().getId().equals(e.getTargetNode().getId()));
    }

    /**
     * Checks if the given graph has negative edge costs and if attribute weight exists
     * @return true, if all edge costs are positive, false otherwise
     */
    public static boolean hasNegativeEdgeWeightOrNone(Graph graph) {
        return graph.getEdgeSet().stream().anyMatch(e -> e.getAttribute(WEIGHT) == null || (int) e.getAttribute(WEIGHT) < 0.);
    }

    /**
     * Checks if the given graph has no egde costs
     * @return true, if all edges have costs, false otherwise
     */
    public static boolean hasNoEdgeWeight(Graph graph) {
        return graph.getEdgeSet().stream().anyMatch(e -> e.getAttribute(WEIGHT) == null);
    }

    /**
     * Colors the given edges in red for visualization.
     * @param edges edges to color
     */
    public static void colorEdgesInRed(List<Edge> edges){
        for (Edge edge: edges) {
            edge.setAttribute("ui.style", "fill-color: red; size: 2px;");
        }
    }

    /**
     * Checks if two graphs are equal. Two graphs are considered equal, if they contain the same nodes and edges
     * and equal attributes on each.
     * @param ref reference graph
     * @param sub subject graph
     * @return true if equal, false otherwise
     */
    public static boolean equals(Graph ref, Graph sub) {
        if (ref == sub) return true; // identity
        if (ref == null || sub == null) return false; // not null
        if (sub.getClass() != ref.getClass()) return false;// same class

        if (!sub.getId().equals(ref.getId())) return false; // must have same id
        if (sub.getEdgeCount() != ref.getEdgeCount()) return false; // same edge count
        if (sub.getNodeCount() != ref.getNodeCount()) return false; // same node count

        /* check nodes */
        boolean equalNodes = sub.getNodeSet().stream().allMatch(node -> {
            Node nodeInRef = ref.getNode(node.getId());
            return nodeInRef != null && areNodeAttributesEqual(node, nodeInRef);
        });
        /* check edges */
        boolean equalEdges = sub.getEdgeSet().stream().allMatch(edge -> {
            Edge edgeInRef = ref.getEdge(edge.getId());
            return edgeInRef != null && areEdgeWeightsEqual(edge, edgeInRef);
        });

        return equalEdges && equalNodes;
    }

    private static boolean areNodeAttributesEqual(Node sub, Node ref){
        Object subAttr = sub.getAttribute(GraphFormat.ATTRIBUTE);
        Object refAttr = ref.getAttribute(GraphFormat.ATTRIBUTE);
        if (subAttr != null && refAttr != null){
            return (int) subAttr == (int) refAttr;
        }
        return subAttr == null && refAttr == null;
    }

    private static boolean areEdgeWeightsEqual(Edge sub, Edge ref){
        Object subWeight = sub.getAttribute(WEIGHT);
        Object refWeight = ref.getAttribute(WEIGHT);
        if (subWeight != null && refWeight != null){
            return (int) subWeight == (int) refWeight;
        }
        return sub.isDirected() == ref.isDirected() && subWeight == null && refWeight == null;
    }

}