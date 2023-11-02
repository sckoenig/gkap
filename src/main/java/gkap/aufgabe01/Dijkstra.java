package gkap.aufgabe01;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;

import java.util.*;

import static gkap.aufgabe01.GraphUtils.*;

public class Dijkstra {

    private static final String WEIGHT = "weight";
    private final Graph graph;
    private final String startNode;
    private final HashMap<String, String> predecessors;
    private final HashMap<String, Integer> distance;
    private final HashMap<String,Boolean> ok;

    public Dijkstra(Graph graph, String startNode) {
        this.graph = graph;
        this.startNode = startNode;
        this.predecessors = new HashMap<>(Map.of(startNode, startNode)); // statt nodenamen könnte man nach der node_id gehen
        this.distance = new HashMap<>(Map.of(startNode, 0));
        this.ok = new HashMap<>();
    }

    public int getShortestPathCost(String targetNode){
        return distance.get(targetNode);
    }

    public List<String> getShortestPathTo(String targetNode){
        List<String> path = new ArrayList<>();
        String currentNode = targetNode;
        path.add(currentNode);
        while(!currentNode.equals(startNode)){
            currentNode = predecessors.get(currentNode);
            path.add(currentNode);
        }
        Collections.reverse(path);
        return path;

    }

    public void calculateShortestPaths(){
        //preconditions: Kantengewichte vorhanden & nicht negativ, zusammenhängend, keine Schlaufen, startknoten muss im graphen sein
        if (graph.getNode(startNode) == null || !isConnected(graph) || containsLoops(graph) || hasNegativeEdgeWeightOrNone(graph)){
            throw new IllegalArgumentException();
        }

        for (Node node : graph.getNodeSet()) {
            this.ok.put(node.getId(), false);
            if (!node.getId().equals(startNode)) this.distance.put(node.getId(), Integer.MAX_VALUE);
        }

        PriorityQueue<String> unhandeledNodes = new PriorityQueue<>((o1, o2) -> distance.get(o1).compareTo(distance.get(o2)));

        Node currentNode = graph.getNode(startNode);
        this.ok.put(startNode, true);
        this.distance.put(startNode, 0);

        do{
            for (Edge edge :currentNode.getLeavingEdgeSet()) {
                String neighbor = edge.getNode1().getId();
                int newDistance = distance.get(currentNode.getId())+(int)edge.getAttribute(WEIGHT);
                if(!ok.get(neighbor) && newDistance < distance.get(neighbor)){
                    distance.put(neighbor, newDistance);
                    predecessors.put(neighbor, currentNode.getId());
                    unhandeledNodes.add(neighbor);
                }
            }
            String node = unhandeledNodes.poll();
            if (node != null) currentNode = graph.getNode(node);
            ok.put(currentNode.getId(), true);
        }while (ok.containsValue(false));

    }

}
