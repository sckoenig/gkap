package gkap.aufgabe01;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.stream.file.FileSource;
import org.graphstream.stream.file.FileSourceFactory;

import java.io.IOException;

public class Utils {
    public Utils() throws IOException {
    }

    public static void main(String[] args) throws IOException {
        Graph graph = new SingleGraph("Graph1");
        String filePath = "src/main/resources/graph_dateien/graph01.grph";
        FileSource fs = null;

        try {
            fs = FileSourceFactory.sourceFor(filePath);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            fs.removeSink(graph);
        }
        fs.addSink(graph);

        try {
            fs.readAll(filePath);
        } catch( IOException e) {
            e.printStackTrace();
        }
        System.out.println(graph);
    }
}
