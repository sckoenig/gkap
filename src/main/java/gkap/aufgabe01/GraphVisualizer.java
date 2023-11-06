package gkap.aufgabe01;

import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;

import java.io.File;
import java.io.FileNotFoundException;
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

    enum Algorithm {
        VISUALIZATION, DIJKSTRA, KRUSKAL
    }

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

        while (true) {
            graphToShow = selectGraphCommandLineMenu(fileMap);
            if (graphToShow == null) break;
            Algorithm algo = chooseAlgorithmFromCLI();

            try {

                switch (algo) {
                    case DIJKSTRA -> {
                        graphToVisulize = GraphFormat.readFromFile(getTestResourcePath() + graphenArt + "\\" + graphToShow, true);

                        System.out.println("Gib den Startknoten an:");
                        System.out.print(">> ");
                        Scanner scanner = new Scanner(System.in);
                        String startNode = scanner.next().trim();

                        System.out.println("Zu welchem Knoten möchten Sie den Pfad?");
                        System.out.print(">> ");
                        String endNode = scanner.next().trim();


                        Dijkstra dijkstra = new Dijkstra(graphToVisulize, startNode);
                        dijkstra.calculateShortestPaths();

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
                    case VISUALIZATION -> {
                        graphToVisulize = GraphFormat.readFromFile(getTestResourcePath() + graphenArt + "\\" + graphToShow, false);
                    }
                }

                graphToVisulize.display();
                System.out.printf("\nBewundern sie diesen schönen Graph!\n");

            } catch (FileNotFoundException fnfe) {
                System.out.printf("Pitty - file not found.\n");
            } catch (IllegalArgumentException iae) {
                System.err.printf("%s\n", iae.getMessage());
            } finally {
                System.out.printf("Nochmal?\n");
            }

        }

    }


    private static Algorithm chooseAlgorithmFromCLI() {
        System.out.println(">> Was möchten Sie mit dem Graphen machen?");
        System.out.println("0 - Visualisierung");
        System.out.println("1 - Dijkstra mit Visualisierung");
        //System.out.println("2 - Kruskal");

        System.out.print(">> ");

        Scanner cliReader = new Scanner(System.in);
        String input;
        int inputInt = -1;
        boolean chosen = false;

        while (!chosen) {
            input = cliReader.next().trim().toLowerCase(); // ließ von der CommandLine

            //Ist die eingabe numerisch?
            if (!input.matches("\\d+")) { //wenn nein frage nach einer Gültigen zahl.
                System.out.println("Bitte geben seine eine Zahl ein");
                continue;
            }
            inputInt = Integer.parseInt(input);
            if (inputInt >= Algorithm.values().length || inputInt < 0) {
                System.out.println("Bitte geben seine eine Zahl zwischen 0 und 2 ein");
            } else {
                chosen = true;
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
        System.out.printf(">> Bitte Wählen sie eine Zahl zwischen 1 und %3d\n", fileMap.size());
        System.out.print(">> ");

        Scanner cliReader = new Scanner(System.in);
        String input;

        while (true) {
            input = cliReader.next().trim().toLowerCase(); // ließ von der CommandLine

            //Exitbefehl zum Beenden des Programms.
            if (input.equals("exit")) {
                System.out.println("Beende - auf Wiedersehn!");
                break;
            }

            //Ist die eingabe numerisch?
            if (!input.matches("\\d+")) { //wenn nein frage nach einer Gültigen zahl.
                System.out.println("Bitte geben seine eine Zahl ein");
            } else if (!fileMap.containsKey(Integer.parseInt(input))) { // Fals eine falsche zahleingeben wurde
                System.out.println("Bitte geben seine eine Zahl ein");
            } else {
                return fileMap.get(Integer.parseInt(input)); // die Eingabe war eine Gültige zahl, welche einem Graphen zugeordnet werden kann.
            }

            System.out.print(">> ");
        }
        return null;
    }

    /**
     * Checks th content of the resource folder and creates a map, with ascending numbers as Key and filenames as value.
     * also prints the map to commandline.
     *
     * @return map of numbers and filenames
     */
    private static Map<Integer, String> printCommandLineMenu() {
        //Set<String> files = listFilesUsingJavaIO(getTestResourcePath()+"graph_dateien");
        Set<String> files = listFilesUsingJavaIO(getTestResourcePath() + graphenArt);
        //files.stream().sorted().forEach(System.out::println);
        Map<Integer, String> fileMap = new HashMap<>();

        System.out.printf("Im verzeichnis: resourcen\\" + graphenArt + " sind folgende Graphen vorhanden: \n");

        int counter = 0;
        for (String graphName : files.stream().sorted().toList()) {
            fileMap.put(++counter, graphName);
            System.out.printf("%3d - %20s\n", counter, graphName);
        }
        return fileMap;
    }


}
