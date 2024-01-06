package gkap.aufgabe03;

import gkap.aufgabe01.GraphFormat;
import gkap.aufgabe01.GraphUtils;
import org.graphstream.graph.Graph;
import org.graphstream.ui.swingViewer.GraphRenderer;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.time.LocalDate;

/**
 * Class for running measurements for the Hierholzer algorithm.
 * See bash script for details.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.out.println("Please provide: [nodeCount] [edgeCount] as Integer");
        }
        int nodeCount = Integer.parseInt(args[0]);
        int edgeCount = Integer.parseInt(args[1]);

        run(nodeCount, edgeCount);
    }
    public static void run(int n, int m) throws IOException {
        Graph graph = EulerUtils.generateEulerianGraph("euler", n, m);
        GraphFormat.writeToFile(graph, "euler.grph");
        graph = GraphFormat.readFromFile("euler.grph", false);

        Hierholzer h = new Hierholzer(graph);
        Tour tour = h.getEulerianTour();
    }
}
