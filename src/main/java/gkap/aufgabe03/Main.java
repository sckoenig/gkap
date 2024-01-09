package gkap.aufgabe03;

import gkap.aufgabe01.GraphFormat;
import org.graphstream.graph.Graph;

import java.io.IOException;

/**
 * Class for running measurements for the Hierholzer algorithm.
 * See bash script and documentation for details.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        // all runs on same graph, we need to first generate a graph and then write to file
        if (args.length == 3 && args[0].equals("-gen")){
            int nodeCount = Integer.parseInt(args[1]);
            int edgeCount = Integer.parseInt(args[2]);
            Graph graph = EulerUtils.generateEulerianGraph("euler", nodeCount, edgeCount);
            GraphFormat.writeToFile(graph, "euler.grph");
            return;
        }
        try {
            Graph g = GraphFormat.readFromFile("euler.grph", false);
            long start = System.currentTimeMillis();
            run(g);
            long end = System.currentTimeMillis();
            System.out.println(end-start);
        } catch (IOException e){
            System.out.println("Create Graph first with -gen nodeCount edgeCount");
        }
    }

    public static void run(Graph g){
        new Hierholzer(g).getEulerianTour();
    }
}
