package gkap.aufgabe01;

import org.graphstream.algorithm.ConnectedComponents;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;


import static gkap.aufgabe01.GraphFormat.WEIGHT;

public class GraphUtils {

    private GraphUtils() {
        //utility
    }


    /**
     * Checks if there is more than one connected component in the graph.
     * @return true, if only one component, false otherwise
     */
    public static boolean isConnected(Graph graph){
        ConnectedComponents cc = new ConnectedComponents(); //Algorithm that computes connected components for a given graph
        cc.init(graph);
        cc.compute();
        return cc.getConnectedComponentsCount() == 1;
    }

    /**
     * Checks, if the given graph contains loop.
     * @return true, if loops are found.
     */
    public static boolean containsLoops(Graph graph){
        // Streams all edges and compares the source and target node. if they are equals, a loop is found. if number of found loops is greater 0, return true.
        return graph.getEdgeSet().stream().anyMatch(e -> e.getSourceNode().getId().equals(e.getTargetNode().getId()));
    }

    /**
     * Checks if the given graph has negative edge costs and if attribute weight exists
     * @return true, if all edge costs are positive
     */
    public static boolean hasNegativeEdgeWeightOrNone(Graph graph) {
        return graph.getEdgeSet().stream().anyMatch(e -> e.getAttribute(WEIGHT) == null || (int) e.getAttribute(WEIGHT) < 0.);
    }

    /**
     * This methode compares the subject-graph to referencegraph.
     * Based on the graph-ID, the Edgeset,Nodeset and Graph-Type it evaluates if the graphs are equal.
     *
     * @param ref - reference graph
     * @param sub - subject graph
     * @return true if graphtype, graph-ID, Egdeset and Nodeset are equals.
     * @author FG
     */
    public static boolean equals(Graph ref, Graph sub) {
        if (ref == sub) return true; // identity
        if (ref == null || sub == null) return false; // Schließe null aus.
        if (sub.getClass() != ref.getClass()) return false;// stelle sicher, dass die graphen von der selben Klasse sind

        if (!sub.getId().equals(ref.getId())) return false; // Haben die graphen die selbe ID?
        if (sub.getEdgeCount() != ref.getEdgeCount()) return false; // Haben sie gleich viele Kanten?
        if (sub.getNodeCount() != ref.getNodeCount()) return false; // Haben sie gleich viele Knoten

        boolean equalNodes = sub.getNodeSet().stream().allMatch(node -> {
            Node nodeInRef = ref.getNode(node.getId());
            return nodeInRef != null && areNodeAttributesEqual(node, nodeInRef);
        });

        boolean equalEdges = sub.getEdgeSet().stream().allMatch(edge -> {
            Edge edgeInRef = ref.getEdge(edge.getId());
            return edgeInRef == null || areEdgeWeightsEqual(edge, edgeInRef);
        });

        return equalEdges && equalNodes;
    }

    private static boolean areNodeAttributesEqual(Node sub, Node ref){
        Object subAttr = sub.getAttribute(GraphFormat.ATTRIBUTE);
        Object refAttr = ref.getAttribute(GraphFormat.ATTRIBUTE);
        if (subAttr == null && refAttr == null) return true;
        if (subAttr != null && refAttr != null){
            return (int) subAttr == (int) refAttr;
        }
        return false;
    }

    private static boolean areEdgeWeightsEqual(Edge sub, Edge ref){
        Object subWeight = sub.getAttribute(WEIGHT);
        Object refWeight = ref.getAttribute(WEIGHT);
        if (subWeight == null && refWeight == null) return true;
        if (subWeight != null && refWeight != null){
            return (int) subWeight == (int) refWeight;
        }
        return false;
    }
}