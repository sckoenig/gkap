package gkap.aufgabe02.measurements;

import gkap.aufgabe02.GraphGenerator;
import gkap.aufgabe02.Kruskal;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class KruskalMeasuring {


    private static final int NODE_COUNT = 100;
    private static final int EGDE_COUNT = 250;
    private static boolean VISULAIZE= false; // Decide if the Visualization will be shown, if possible


    //TODO: für steigende n laufzeit messen -> Laufzeitdiagramm
    //private static List<Integer> nodeList = Arrays.asList(10,100,1000,10000,100000,1000000,2000000,3000000,40000000,5000000,8000000);//,10000,100000,100000);
    //private static List<Integer> nodeList = Arrays.asList(4000000,5000000,8000000);//,10000,100000,100000);
    private static List<Integer> nodeList = Arrays.asList(10,100,1000,10000,100000,1000000,2000000,3000000,4000000,5000000,8500000);//,10000,100000,100000);
    private static List<Integer> egdeList = Arrays.asList(5,50,500);//,5000,50000,50000);

    private static final int MAX_NODE_COUNT = 10000; // For decision, should the graph be visualized. If NODE_COUNT exceeds this value, no visualization is generated

    private static final int RUNS = 10;

    public static void main(String[] args) {

        System.setProperty("org.graphstream.ui.renderer", "org.graphstream.ui.j2dviewer.J2DGraphRenderer");

        int egdeCount=0;

        long startTime=0L;
        long generationFinishTime=0L;
        long kruskalFinishTime=0L;
        long gsKruskalFinishTime=0L;
        long generationTime = 0L;
        long ownKruskalDuration = 0L;
        long gsKruskalDuration = 0L;
        List<Edge> msf=null;
        Kruskal kruskal1=null;
        Graph graph1=null;

        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        String todayString = df.format(new Date());
        List<String> header = Arrays.asList("Anzahl Knoten", "Anzahl Kanten", "GenerationTime", "ownKruskal", "gsKruskal");
        List<String> values;

        for(int run=0;run<RUNS;run++) {
            System.out.printf("Beginne mit Durchlauf: %d von %d\n", run, RUNS);

            for (int nodeCount : nodeList) {
                egdeCount = nodeCount;

                startTime = 0L;
                generationFinishTime = 0L;
                kruskalFinishTime = 0L;
                gsKruskalFinishTime = 0L;
                generationTime = 0L;
                ownKruskalDuration = 0L;
                gsKruskalDuration = 0L;
                msf = null;
                kruskal1 = null;
                graph1 = null;


                startTime = System.currentTimeMillis();
                //graph1 = GraphGenerator.createRandomGraph("graph1", NODE_COUNT, EGDE_COUNT);
                graph1 = GraphGenerator.createRandomGraph("graph1", nodeCount, egdeCount);
                //System.out.println("Graph erstellt!");
                generationFinishTime = System.currentTimeMillis();

                kruskal1 = new Kruskal(graph1);
                msf = kruskal1.findMinimumSpanningForest();

                kruskalFinishTime = System.currentTimeMillis();

                org.graphstream.algorithm.Kruskal kruskal = new org.graphstream.algorithm.Kruskal("ui.class", "intree", "notintree");

                kruskal.init(graph1);
                kruskal.compute();

                gsKruskalFinishTime = System.currentTimeMillis();

                generationTime = generationFinishTime - startTime;
                ownKruskalDuration = kruskalFinishTime - generationFinishTime;
                gsKruskalDuration = gsKruskalFinishTime - kruskalFinishTime;
                System.out.println("Gesamtgewicht nach GS: " + kruskal.getTreeWeight());

                System.out.println("Gesamtgewicht nach eigenem Kruskal: " + kruskal1.getWeight());

                System.out.printf("Anzahl Knoten: %10d, Anzahl Kanten: %10d, GenerationTime: %d, ownKruskal: %d, gsKruskal: %d\n",
                        nodeCount,
                        egdeCount,
                        generationTime,
                        ownKruskalDuration,
                        gsKruskalDuration);

                values = Arrays.asList(String.valueOf(nodeCount),
                        String.valueOf(egdeCount),
                        String.valueOf(generationTime),
                        String.valueOf(ownKruskalDuration),
                        String.valueOf(gsKruskalDuration));

                saveDurationMeasurements(todayString + "_Messung_Laufzeit_Durchlauf" + run + ".csv", header, values);
            }
        }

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
