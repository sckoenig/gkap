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
    private final HashMap<String,Boolean> ok;
    private final Set<String> unhandeledNodes;

    public Dijkstra(Graph graph, String startNode) {
        this.graph = graph;
        this.startNode = startNode;
        this.predecessors = new HashMap<>(Map.of(startNode, startNode));
        this.distance = new HashMap<>(Map.of(startNode, 0));
        this.ok = new HashMap<>();
        this.unhandeledNodes = new HashSet<>();

        for (Node node : graph.getNodeSet()) {
            this.ok.put(node.getId(), false);
            if (!node.getId().equals(startNode)) this.distance.put(node.getId(), Integer.MAX_VALUE);
            unhandeledNodes.add(node.getId());
        }
    }

    /**
     * Gets the cost of the shortest Path between starting node and target node.
     * @param targetNode target node
     * @return cost or Integer.MAX_VALUE if taget node is unreachable
     */
    public int getShortestPathCost(String targetNode){
        if (graph.getNode(targetNode) == null) throw new IllegalArgumentException("Target Node not in Graph");
        return distance.get(targetNode);
    }

    /**
     * Gets the path between starting node and target node in form of a list.
     * @param targetNode target node
     * @return list of nodes or empty list if target node is unreachable
     */
    public List<String> getShortestPathTo(String targetNode) throws IllegalArgumentException{
        if (graph.getNode(targetNode) == null) throw new IllegalArgumentException("Target Node not in Graph");

        List<String> path = new ArrayList<>();
        if (predecessors.get(targetNode) != null) {
            String currentNode = targetNode;
            path.add(currentNode);
            while(!currentNode.equals(startNode)){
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
    public void calculateShortestPaths(){
        /* preconditions */
        if (graph.getNode(startNode) == null || !isConnected(graph) || containsLoops(graph) || hasNegativeEdgeWeightOrNone(graph)){
            throw new IllegalArgumentException();
        }

        /* algorithm */
        Node currentNode;
        do {
            String node = Collections.min(unhandeledNodes, (o1, o2) -> distance.get(o1).compareTo(distance.get(o2)));
            unhandeledNodes.remove(node);
            currentNode = graph.getNode(node);
            ok.put(currentNode.getId(), true);

            for (Edge edge :currentNode.getLeavingEdgeSet()) {
                String neighbor = edge.getNode1().getId();

                if (distance.get(currentNode.getId()) == Integer.MAX_VALUE) break; //unreachable node

                int newDistance = distance.get(currentNode.getId())+(int)edge.getAttribute(WEIGHT);
                if(!ok.get(neighbor) && newDistance < distance.get(neighbor)){
                    distance.put(neighbor, newDistance);
                    predecessors.put(neighbor, currentNode.getId());
                    unhandeledNodes.add(neighbor);
                }
            }
        } while (!unhandeledNodes.isEmpty());
    }

}
