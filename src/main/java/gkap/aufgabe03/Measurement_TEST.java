package gkap.aufgabe03;

import org.graphstream.graph.Graph;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Class for running measurements for the Hierholzer algorithm.
 * Runtime in ms and energy consumption in TODO are measured and written to .csv files.
 */
public class Measurement_TEST {

    private static final String ID = "TeamA_G03";
    private static final int SKIP = 3;
    private static final int RUNS = 10;
    private static final String INFO = "Team "+ ID + "%nGraphtyp Multigraph%nKantenanzahl %s%nHardware TODO%nMesswerkzeug JoularJX%n";
    private static final String HEADER = "Run Laufzeit(ms) Energie(-)%n";
    private static final HashMap<Integer, Integer> NODE_EDGE_COUNT_MAP = new HashMap<>(Map.of(100, 3000, 1000, 400000, 10000, 1000000));

    public static void main(String[] args) {
        for (Map.Entry<Integer, Integer> entry : NODE_EDGE_COUNT_MAP.entrySet()) {
            runMeasurement(entry.getKey(), entry.getValue());
        }
    }

    /**
     * Runs runtime and energy measurements for given node and edge count.
     *
     * @param nodes  node count
     * @param edges  edge count
     */
    private static void runMeasurement(int nodes, int edges) {
        File file = setupCSV(nodes, edges);
        Graph graph = EulerUtils.generateEulerianGraph("euler", nodes, edges);

        long algoStartTime;
        long algoEndTime;
        long energy = 0; //TODO

        try (FileWriter writer = new FileWriter(file, true)){

            /* warm up */
            for (int i = 0; i < SKIP; i++) {
                new Hierholzer(graph).getEulerianTour();
            }

            /* measuring average runtime and energy */
            for (int i = 0; i < RUNS; i++) {
                algoStartTime = System.currentTimeMillis();
                new Hierholzer(graph).getEulerianTour();
                algoEndTime = System.currentTimeMillis();

                writer.append(String.format("%s %s %s%n", i, algoEndTime-algoStartTime, energy));
            }

        } catch (IOException e){
            e.printStackTrace();
        }
    }

    /**
     * Creates a CSV file with header.
     *
     * @return File
     */
    private static File setupCSV(int nodes, int edges) {
        File measurementFile = new File(String.format("%s_%s_%s_%s.csv", ID, nodes, edges, LocalDate.now()));

        try (FileWriter writer = new FileWriter(measurementFile, true)) {
            writer.append(String.format(INFO, edges));
            writer.append(String.format(HEADER));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return measurementFile;
    }

}
