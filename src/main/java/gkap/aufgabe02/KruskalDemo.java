package gkap.aufgabe02;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.junit.rules.Stopwatch;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class KruskalDemo {


    private static final int NODE_COUNT = 10000;
    private static final int EGDE_COUNT = 2500;
    private static boolean VISULAIZE= false; // Decide if the Visualization will be shown, if possible


    //TODO: für steigende n laufzeit messen -> Laufzeitdiagramm
    private static List<Integer> nodeList = Arrays.asList(10,100,1000,10000,100000,100000);
    private static List<Integer> egdeList = Arrays.asList(5,50,500,5000,50000,50000);

    private static final int MAX_NODE_COUNT = 10000; // For decision, should the graph be visualized. If NODE_COUNT exceeds this value, no visualization is generated

    public static void main(String[] args) {

        System.setProperty("org.graphstream.ui.renderer", "org.graphstream.ui.j2dviewer.J2DGraphRenderer");

        long startTime = System.currentTimeMillis();
        Graph graph1 = GraphGenerator.createRandomGraph("graph1", NODE_COUNT, EGDE_COUNT);
        //System.out.println("Graph erstellt!");
        long generationFinishTime = System.currentTimeMillis();

        Kruskal kruskal1 = new Kruskal(graph1);
        List<Edge> msf = kruskal1.findMinimumSpanningForest();

        long kruskalFinishTime = System.currentTimeMillis();

        org.graphstream.algorithm.Kruskal kruskal = new org.graphstream.algorithm.Kruskal("ui.class", "intree", "notintree");

        kruskal.init(graph1);
        kruskal.compute();

        long gsKruskalFinishTime = System.currentTimeMillis();

        long generationTime = generationFinishTime-startTime;
        long ownKruskalDuration = kruskalFinishTime - generationFinishTime;
        long gsKruskalDuration = gsKruskalFinishTime - kruskalFinishTime;
        System.out.println("Gesamtgewicht nach GS: " +kruskal.getTreeWeight());

        System.out.println("Gesamtgewicht nach eigenem Kruskal: " + kruskal1.getWeight());

        System.out.printf("Anzahl Knoten: %10d, Anzahl Kanten: %10d, GenerationTime: %d, ownKruskal: %d, gsKruskal: %d\n",
                NODE_COUNT,
                EGDE_COUNT,
                generationTime,
                ownKruskalDuration,
                gsKruskalDuration);
        List<String> header = Arrays.asList("Anzahl Knoten","Anzahl Kanten","GenerationTime","ownKruskal","gsKruskal");
        List<String> values =Arrays.asList( String.valueOf(NODE_COUNT),
                String.valueOf(EGDE_COUNT),
                String.valueOf(generationTime),
                String.valueOf(ownKruskalDuration),
                String.valueOf(gsKruskalDuration));

        saveDurationMeasurements("2023-11-29_Messung_Laufzeit.csv",header,values);

        if (VISULAIZE && NODE_COUNT < MAX_NODE_COUNT ) {
            for (Edge edge : msf) {
                edge.setAttribute("ui.style", "fill-color: red; size: 2px;");
            }
            graph1.display();
        }

    }

    /**
     * Method to save the time-measurements during Graph-creation und Kruskal-execution.
     * Save the results to some file with the given name and save it in the current working directory.
     *
     * You may define a header for the data, as the file is intended to be an CSV.
     *
     * @param fileName Name for the result file, mainly intended to give it a date.
     * @param header Headline for the CSV file
     * @param measuerments A list of (String) Values for a single run.
     */
    private static void saveDurationMeasurements(String fileName, List<String> header, List<String> measuerments){

        String currentDirectory = System.getProperty("user.dir");
        //System.out.printf("Das aktuelle verzeichnis ist: " + currentDirectory);

        String filePath = currentDirectory+"/"+fileName;
        FileWriter writer = null;
        File measurementFile = null;
        try {
            measurementFile = new File(filePath);
            if (measurementFile.createNewFile()) {
                // Create new File
                writer = new FileWriter(filePath,true);
                writer.write(String.join("\t", header));
                writer.append("\n");
                writer.append(String.join("\t", measuerments));
                writer.append("\n");
                writer.close();
            } else {
                //File already exists
                writer = new FileWriter(filePath,true);
                writer.append(String.join("\t", measuerments));
                writer.append("\n");
                writer.close();
            }
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }


    }
}
