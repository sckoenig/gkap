package gkap;

import gkap.aufgabe01.Dijkstra;
import gkap.aufgabe01.GraphFormat;
import gkap.aufgabe01.GraphUtils;
import gkap.aufgabe02.GraphGenerator;
import gkap.aufgabe02.Kruskal;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * This Class fulfills the job to visualize the given graph-files.
 */
public class GraphVisualizer {

    private GraphVisualizer(){
        //utility
    }

    private static final Random RANDOM = new Random();

    /**
     * Choose Use Case from 0-3.
     */
    enum Algorithm {
        VISUALIZATION, DIJKSTRA, KRUSKAL, EULER
    }

    private static final int MIN_NODES = 1;
    private static final int MAX_NODES = 200;
    private static final int MAX_EDGES = 400;
    private static final String UI_STYLE = "ui.style";
    private static final String DIRECTORY = "gkap";

    /**
     * Utility Function, returns the absolute path of resource-directory.
     *
     * @return absolutPath of Resource Directory
     */
    private static String getTestResourcePath() {
        Path resourceDirectory = Paths.get("src", "main", "resources");
        String absolutePath = resourceDirectory.toFile().getAbsolutePath();
        return absolutePath + "\\";
    }

    /**
     * Utility Function,
     *
     * @return Set of Filenames contained in the given directory
     */
    private static Set<String> listFilesUsingJavaIO(String dir) {
        // Quelle: https://www.baeldung.com/java-list-directory-files
        return Stream.of(new File(dir).listFiles())
                .filter(file -> !file.isDirectory())
                .map(File::getName)
                .collect(Collectors.toSet());
    }

    /**
     * Creates a simple Commandline Menu, prompts the user to choose a graphfile from Resource Folder,
     * an algorithm to use and trys to visualize the graph.
     * If the graph-file is valid, the graph is drawn with swing-interface.
     */
    public static void main(String[] args) {
        /* Set renderer. Visualizes loops and multiple edges in contrast to ("org.graphstream.ui", "swing")*/
        System.setProperty("org.graphstream.ui.renderer", "org.graphstream.ui.j2dviewer.J2DGraphRenderer"); //allows multiple edges and loops

        Map<Integer, String> fileMap = printCommandLineMenu();
        Graph graphToVisualize;
        String graphToShow;
        Scanner cliReader = new Scanner(System.in);

        while (true) {
            graphToShow = selectGraphCommandLineMenu(fileMap);
            if (graphToShow == null) break; //when user uses "exit"

            try {
                if (!graphToShow.isEmpty()){
                    graphToVisualize = GraphFormat.readFromFile(getTestResourcePath() + DIRECTORY + "\\" + graphToShow, false);
                } else {
                    int nodes = RANDOM.nextInt(MIN_NODES, MAX_NODES);
                    int edges = RANDOM.nextInt(nodes, MAX_EDGES);
                    log(String.format("Zufälliger Graph mit %s Knoten und %s Kanten erzeugt.%n", nodes, edges));
                    graphToVisualize = GraphGenerator.createRandomGraph("random", nodes, edges);
                }

                Algorithm algo = chooseAlgorithmFromCLI(cliReader);

                switch (algo) {
                    case VISUALIZATION -> {
                        //do nothing
                    }
                    case DIJKSTRA -> runDijkstra(graphToVisualize, cliReader);
                    case KRUSKAL -> runKruskal(graphToVisualize);
                    case EULER -> {
                        //nothing yet
                    }
                }
                if (graphToVisualize != null) {
                    graphToVisualize.display();
                    log("Bewundern sie diesen schönen Graph!");
                }

            } catch (Exception e) {
                log(e.getMessage());
            } finally {
                log("Nochmal?");
            }
        }
    }

    /**
     * Prompts the user to choose a use case for the graph.
     * @param cliReader cli reader
     * @return chosen Algorithm
     */
    private static Algorithm chooseAlgorithmFromCLI(Scanner cliReader) {
        log(">> Was möchten Sie mit dem Graphen machen?");
        log("0 - Visualisierung");
        log("1 - Dijkstra mit Visualisierung");
        log("2 - Kruskal mit Visualisierung");

        int inputInt = 0;
        boolean chosen = false;

        while (!chosen) {
            prompt();

            if (cliReader.hasNextInt()) {
                inputInt = cliReader.nextInt();
                if (inputInt < Algorithm.values().length && inputInt >= 0) {
                    chosen = true;
                }
            } else {
                cliReader.next(); //throw away wrong input
            }
        }
        return Algorithm.values()[inputInt];
    }


    /**
     * Prompts the user to select a file.
     * @param fileMap map of files in directory
     * @return filename
     */
    private static String selectGraphCommandLineMenu(Map<Integer, String> fileMap) {
        log(">> mit eingabe \"exit\" beenden Sie das Programm");
        log(String.format(">> Bitte Wählen sie eine Zahl zwischen 1 und %d, oder geben Sie \"random\" für einen zufälligen Graphen ein.", fileMap.size()));

        Scanner cliReader = new Scanner(System.in);
        String input;
        String result = null;

        while (result == null) {
            prompt();
            input = cliReader.next().trim().toLowerCase();

            //Exitbefehl zum Beenden des Programms.
            if (input.equals("exit")) {
                log("Beende - auf Wiedersehn!");
                break;
            }

            if (input.matches("random")) {
                return "";
            } else if (!input.matches("\\d+") || !fileMap.containsKey(Integer.parseInt(input))){
                log("Bitte geben seine eine Zahl oder \"random\" ein");
            } else {
                result = fileMap.get(Integer.parseInt(input)); // die Eingabe war eine Gültige zahl, welche einem Graphen zugeordnet werden kann.
            }
        }
        return result;
    }

    /**
     * Checks th content of the resource folder and creates a map, with ascending numbers as Key and filenames as value.
     * also prints the map to commandline.
     *
     * @return map of numbers and filenames
     */
    private static Map<Integer, String> printCommandLineMenu() {
        Set<String> files = listFilesUsingJavaIO(getTestResourcePath() + DIRECTORY);
        Map<Integer, String> fileMap = new HashMap<>();

        log("Im verzeichnis: resourcen\\" + DIRECTORY + " sind folgende Graphen vorhanden:");

        int counter = 0;
        for (String graphName : files.stream().sorted().toList()) {
            fileMap.put(++counter, graphName);
            log(String.format("%3d - %20s", counter, graphName));
        }
        return fileMap;
    }

    private static void runKruskal(Graph graph){
        Kruskal kruskal = new Kruskal(graph);
        List<Edge> minimumSpanningForest = kruskal.findMinimumSpanningForest();

        GraphUtils.colorEdgesInRed(minimumSpanningForest);
        log("Gesamtgewicht: " + kruskal.getWeight());
    }

    /**
     * Runs the Dijkstra algorithm and visualizes the path from start to end node.
     * @param graphToVisulize graph to run dijkstra on
     */
    private static void runDijkstra(Graph graphToVisulize, Scanner cliReader){
        log(graphToVisulize.getNodeSet());
        log("Gen Sie den Startknoten an:");
        prompt();
        String startNode = cliReader.next().trim();
        log("Zu welchem Knoten möchten Sie den Pfad?");
        prompt();
        String endNode = cliReader.next().trim();

        Dijkstra dijkstra = new Dijkstra(graphToVisulize, startNode);
        dijkstra.calculateShortestPaths();
        graphToVisulize.getNode(startNode).setAttribute(UI_STYLE,"fill-color: blue; size: 8px;");
        graphToVisulize.getNode(endNode).setAttribute(UI_STYLE,"fill-color: green; size: 8px;");

        List<String> path = dijkstra.getShortestPathTo(endNode);
        for (int i = 0; i < path.size() - 1; i++) {
            Node start = graphToVisulize.getNode(path.get(i));
            Node end = graphToVisulize.getNode(path.get(i + 1));
            start.getEdgeBetween(end).setAttribute(UI_STYLE, "fill-color: red; size: 2px;");
        }

        log(dijkstra.getShortestPathCost(endNode));
        log(path);
    }

    private static void log(Object string){
        System.out.println(string);
    }

    private static void prompt(){
        System.out.print(">> ");
    }
}
