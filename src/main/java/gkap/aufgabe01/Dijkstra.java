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
    Set<String> unhandeledNodes;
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

    public int getShortestPathCost(String targetNode){
        if (graph.getNode(targetNode) == null) throw new IllegalArgumentException("Target Node not in Graph");
        return distance.get(targetNode);
    }

    public List<String> getShortestPathTo(String targetNode){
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
