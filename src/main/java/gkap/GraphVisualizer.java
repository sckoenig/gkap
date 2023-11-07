package gkap;

import gkap.aufgabe01.Dijkstra;
import gkap.aufgabe01.GraphFormat;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * This Class fullfill the job, to visualize the given graph-files
 */
public class GraphVisualizer {

    /**
     * Choose Use Case from 0-2.
     */
    enum Algorithm {
        VISUALIZATION, DIJKSTRA, KRUSKAL
    }

    /**
     * Choose directory 0-2. //TODO
     */
    enum Praktikum {
        FIRST("gkap1"), SECOND("gkap2"), THIRD("gkap3");

        private final String folder;

        private Praktikum(String folder) {
            this.folder = folder;
        }
    }

    private static String graphenArt = "gkap1";//"graph_datein" // TODO: Verbesserung der Graph-Art-Auswahl. Ob normale oder euler grph.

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
     * Creates a simple Commandline Menu, prompts the user to choose a graphfile from Resource Folder and
     * trys to visualize this graph.
     * If the graph-file is valid, the graph is drawn with swing-interface.
     *
     * @param args
     */
    public static void main(String[] args) {
        Map<Integer, String> fileMap = printCommandLineMenu();
        System.setProperty("org.graphstream.ui", "swing");
        Graph graphToVisulize = null;
        String graphToShow = null;
        Scanner cliReader = new Scanner(System.in);

        while (true) {
            graphToShow = selectGraphCommandLineMenu(fileMap);
            if (graphToShow == null) break;
            Algorithm algo = chooseAlgorithmFromCLI(cliReader);

            try {
                switch (algo) {
                    case DIJKSTRA -> {
                        graphToVisulize = GraphFormat.readFromFile(getTestResourcePath() + graphenArt + "\\" + graphToShow, true);
                        System.out.println(graphToVisulize.getNodeSet());
                        System.out.println("Gib den Startknoten an:");
                        System.out.print(">> ");
                        String startNode = cliReader.next().trim();
                        System.out.println("Zu welchem Knoten möchten Sie den Pfad?");
                        System.out.print(">> ");
                        String endNode = cliReader.next().trim();
                        runDijkstra(graphToVisulize, startNode, endNode);
                    }
                    case KRUSKAL -> {
                        runKruskal();
                    }
                    case VISUALIZATION -> {
                        graphToVisulize = GraphFormat.readFromFile(getTestResourcePath() + graphenArt + "\\" + graphToShow, false);
                    }
                }
                if (graphToVisulize != null) {
                    graphToVisulize.display();
                    System.out.printf("\nBewundern sie diesen schönen Graph!\n");
                }
            } catch (IOException ioe) {
                System.out.println("Pitty - file not found.");
            } catch (IllegalArgumentException iae) {
                System.err.printf("%s\n", iae.getMessage());
            } finally {
                System.out.printf("Nochmal?\n");
            }
        }
    }


    private static Algorithm chooseAlgorithmFromCLI(Scanner cliReader) {
        System.out.println(">> Was möchten Sie mit dem Graphen machen?");
        System.out.println("0 - Visualisierung");
        System.out.println("1 - Dijkstra mit Visualisierung");
        System.out.println("2 - Kruskal mit Visualisierung (TBD)");

        int inputInt = 0;
        boolean chosen = false;

        while (!chosen) {
            System.out.print(">> ");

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
     * @param fileMap
     * @return
     */
    private static String selectGraphCommandLineMenu(Map<Integer, String> fileMap) {
        System.out.printf(">> mit eingabe \"exit\" beenden Sie das Programm\n");
        System.out.printf(">> Bitte Wählen sie eine Zahl zwischen 1 und %d\n", fileMap.size());

        Scanner cliReader = new Scanner(System.in);
        String input;
        String result = null;

        while (result == null) {
            System.out.print(">> ");
            input = cliReader.next().trim().toLowerCase(); // ließ von der CommandLine

            //Exitbefehl zum Beenden des Programms.
            if (input.equals("exit")) {
                System.out.println("Beende - auf Wiedersehn!");
                break;
            }

            //Ist die eingabe numerisch?
            if (!input.matches("\\d+") || !fileMap.containsKey(Integer.parseInt(input))) { //wenn nein frage nach einer Gültigen zahl.
                System.out.println("Bitte geben seine eine Zahl ein");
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
        Set<String> files = listFilesUsingJavaIO(getTestResourcePath() + graphenArt);
        Map<Integer, String> fileMap = new HashMap<>();

        System.out.printf("Im verzeichnis: resourcen\\" + graphenArt + " sind folgende Graphen vorhanden: \n");

        int counter = 0;
        for (String graphName : files.stream().sorted().toList()) {
            fileMap.put(++counter, graphName);
            System.out.printf("%3d - %20s\n", counter, graphName);
        }
        return fileMap;
    }

    private static void runKruskal(){
        System.out.println("TBD!");
    }

    /**
     * Runs the Dijkstra algorithm and visualizes the path from start to end node.
     * @param graphToVisulize graph to run dijkstra on
     * @param startNode path start node
     * @param endNode path end node
     */
    private static void runDijkstra(Graph graphToVisulize, String startNode, String endNode){
        Dijkstra dijkstra = new Dijkstra(graphToVisulize, startNode);
        dijkstra.calculateShortestPaths();
        graphToVisulize.getNode(startNode).setAttribute("ui.style","fill-color: blue; size: 8px;");
        graphToVisulize.getNode(endNode).setAttribute("ui.style","fill-color: green; size: 8px;");

        List<String> path = dijkstra.getShortestPathTo(endNode);
        for (int i = 0; i < path.size() - 1; i++) {
            Node start = graphToVisulize.getNode(path.get(i));
            Node end = graphToVisulize.getNode(path.get(i + 1));
            start.getEdgeBetween(end).setAttribute("ui.style", "fill-color: red; size: 2px;");
        }

        org.graphstream.algorithm.Dijkstra gsDijkstra = new org.graphstream.algorithm.Dijkstra(org.graphstream.algorithm.Dijkstra.Element.EDGE, null, "weight");
        gsDijkstra.init(graphToVisulize);
        gsDijkstra.setSource(graphToVisulize.getNode(startNode));
        gsDijkstra.compute();
        int result = dijkstra.getShortestPathCost(endNode);
        double resultGs = gsDijkstra.getPathLength(graphToVisulize.getNode(endNode));

        System.out.println((result == (int) resultGs));

        System.out.println(dijkstra.getShortestPathCost(endNode));
        System.out.println(path);
    }
}
