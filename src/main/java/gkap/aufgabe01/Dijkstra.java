package gkap.aufgabe01;

import org.graphstream.algorithm.ConnectedComponents;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;

import java.util.*;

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
        if (graph.getNode(startNode) == null || !isConnected() || containsLoops() || hasNegativeEdgeWeightOrNone()){
            throw new IllegalArgumentException();
        }

        for (Node node : graph.getNodeSet()) {
            this.ok.put(node.getId(), false);
            if (!node.getId().equals(startNode)) this.distance.put(node.getId(), Integer.MAX_VALUE);
        }

        PriorityQueue<String> unhandeledNodes = new PriorityQueue<>((o1, o2) -> distance.get(o1).compareTo(distance.get(o2)));

        Node currentNode = graph.getNode(startNode);
        this.predecessors.put(startNode,startNode); // FG:2023-11-02: Wir hatten dem Startknoten keinenVorgänger mitgeteilt.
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

    /**
     * Checks if there is more than one connected component in the graph.
     * @return true, if only one component, false otherwise
     */
    private boolean isConnected(){
        ConnectedComponents cc = new ConnectedComponents(); //Algorithm that computes connected components for a given graph
        cc.init(this.graph);
        cc.compute();
        return cc.getConnectedComponentsCount() == 1;
    }

    /**
     * Checks, if the given graph contains loop.
     * @return true, if loops are found.
     */
    private boolean containsLoops(){
        // Streams all edges and compares the source and target node. if they are equals, a loop is found. if number of found loops is greater 0, return true.
        return graph.getEdgeSet().stream().anyMatch(e -> e.getSourceNode().getId().equals(e.getTargetNode().getId()));

    }

    /**
     * Checks if the given graph has negative edge costs and if attribute weight exists
     * @return true, if all edge costs are positive
     */
    private boolean hasNegativeEdgeWeightOrNone() {
        return graph.getEdgeSet().stream().anyMatch(e -> e.getAttribute(WEIGHT) == null || (int) e.getAttribute(WEIGHT) < 0.);
    }
}
