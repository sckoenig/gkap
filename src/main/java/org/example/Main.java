package org.example;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.DefaultGraph;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.stream.file.FileSource;
import org.graphstream.stream.file.FileSourceFactory;

import java.io.IOException;

public class Main {
    public Main() throws IOException {
    }

    public static void main(String[] args) throws IOException {

        // Erstellen Sie einen neuen Graphen
        Graph graph = new SingleGraph("MeinGraph");

        // Erstellen Sie eine Instanz der FileSource-Klasse
        FileSource fileSource = FileSourceFactory.sourceFor("/Users/leo/GKAP/graph_dateien/graph02.grph");

        // Setzen Sie den Attributempfänger für den Graphen
        fileSource.addSink(graph);

        try {
            // Starten Sie den Lesevorgang
            fileSource.begin("grph");

            // Lesen Sie alle Ereignisse aus der Datei und aktualisieren Sie den Graphen
            while (fileSource.nextEvents()) {
                // Hier können Sie weitere Verarbeitungsschritte für jedes Ereignis durchführen
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Beenden Sie den Lesevorgang
            fileSource.end();
        }
    }
}
