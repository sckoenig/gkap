package gkap.aufgabe01;

import org.graphstream.graph.Graph;

public class Main {

    public static void main(String[] args) {
        if(args.length > 0){
            System.setProperty("org.graphstream.ui", "swing");
            GraphReader reader = new GraphReader();
            Graph graph = reader.readGraphFromFile(args[0]);
            if (graph != null) {
                graph.display();
                System.out.println(graph.getEdgeSet().size());
                System.out.println(graph.getEdgeSet());
            }
        }
    }

}
