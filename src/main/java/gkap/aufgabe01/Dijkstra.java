package gkap.aufgabe01;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;

import java.util.*;

import static gkap.aufgabe01.GraphFormat.WEIGHT;
import static gkap.aufgabe01.GraphUtils.*;

public class Dijkstra {

    private final Graph graph;
    private final String startNode;
    private final HashMap<String, String> predecessors;
    private final HashMap<String, Integer> distance;
    private final Set<Node> unhandledNodes;

    public Dijkstra(Graph graph, String startNode) {
        checkPreconditions(graph, startNode);
        this.graph = graph;
        this.startNode = startNode;
        this.predecessors = new HashMap<>();
        this.distance = new HashMap<>();
        this.unhandledNodes = new HashSet<>();

        initializeDataStructures();
    }

    private void initializeDataStructures() {
        for (Node node : graph.getNodeSet()) {
            if (!node.getId().equals(startNode)) {
                this.distance.put(node.getId(), Integer.MAX_VALUE);
            } else {
                this.distance.put(startNode, 0);
                this.predecessors.put(startNode, startNode);
            }
            unhandledNodes.add(node);
        }
    }

    /**
     * Gets the cost of the shortest Path between starting node and target node.
     *
     * @param targetNode target node
     * @return cost or Integer.MAX_VALUE if taget node is unreachable
     */
    public int getShortestPathCost(String targetNode) {
        if (graph.getNode(targetNode) == null) throw new IllegalArgumentException("Target Node not in Graph");
        return distance.get(targetNode);
    }

    /**
     * Gets the path between starting node and target node in form of a list.
     *
     * @param targetNode target node
     * @return list of nodes or empty list if target node is unreachable
     */
    public List<String> getShortestPathTo(String targetNode) throws IllegalArgumentException{
        if (graph.getNode(targetNode) == null) throw new IllegalArgumentException("Target Node not in Graph");

        List<String> path = new ArrayList<>();
        if (predecessors.get(targetNode) != null) { // targetnode reachable
            String currentNode = targetNode;
            path.add(currentNode);
            while (!currentNode.equals(startNode)) {
                currentNode = predecessors.get(currentNode);
                path.add(currentNode);
            }
            Collections.reverse(path);
        }
        return path;
    }

    /**
     * Calculates the shortest path between starting node and every other node in the graph.
     */
    public void calculateShortestPaths() {
        Node currentNode;

        while (!unhandledNodes.isEmpty()) {

            /* choose next node */
            currentNode = chooseNextNode();
            if (distance.get(currentNode.getId()) == Integer.MAX_VALUE) return; //no reachable node left
            unhandledNodes.remove(currentNode);

            /* handle neighbors
             * edgeSet contains ALL leaving, entering and undirected edges. A check (currentNode = startNode?) is needed
             * for directed edges to only visit reachable neighbors */
            for (Edge edge : currentNode.getEdgeSet()) {

                if (!edge.isDirected() || currentNode.getId().equals((edge.getSourceNode().getId()))) { //reachable neighbor?
                    Node neighbor = getNeighborId(edge, currentNode);
                    String neighborId = neighbor.getId();
                    int newDistance = distance.get(currentNode.getId()) + (int) edge.getAttribute(WEIGHT);

                    if (unhandledNodes.contains(neighbor) && newDistance < distance.get(neighborId)) {
                        distance.put(neighborId, newDistance);
                        predecessors.put(neighborId, currentNode.getId());
                    }
                }
            }
        }
    }

    /**
     * Checks the Dijkstra preconditions.
     * @param graph graph to check
     * @param startNode node where dijkstra starts
     */
    private void checkPreconditions(Graph graph, String startNode) {
        if (graph.getNode(startNode) == null || !isConnected(graph) || containsLoops(graph) || hasNegativeEdgeWeightOrNone(graph)) {
            throw new IllegalArgumentException("Preconditions unfulfilled");
        }
    }

    /**
     * Finds the neighbor on undirected edges.
     *
     * @param edge        undirected edge
     * @param currentNode current node
     * @return currentNode's neighbor's id
     */
    private Node getNeighborId(Edge edge, Node currentNode) {
        Node start = edge.getSourceNode();
        Node end = edge.getTargetNode();
        return start.getId().equals(currentNode.getId()) ? end : start;
    }

    /**
     * Chooses the next node to visit.
     * @return next Node
     */
    private Node chooseNextNode() {
        return Collections.min(unhandledNodes, (o1, o2) -> distance.get(o1.getId()).compareTo(distance.get(o2.getId())));
    }
}
