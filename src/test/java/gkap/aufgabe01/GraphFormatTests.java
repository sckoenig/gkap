package gkap.aufgabe01;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.DefaultGraph;
import org.graphstream.graph.implementations.MultiGraph;
import org.junit.jupiter.api.Test;
import scala.util.parsing.combinator.testing.Str;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class GraphFormatTests {

    private String getTestResourcePath() {
        Path resourceDirectory = Paths.get("src", "test", "resources");
        String absolutePath = resourceDirectory.toFile().getAbsolutePath();
        return absolutePath + "\\";
    }

    private String getTestResourcePathMac() {
        Path resourceDirectory = Paths.get("src", "test", "resources");
        String absolutePath = resourceDirectory.toFile().getAbsolutePath();
        return absolutePath + "/";
    }

    /* READ FILE */
    @Test
    public void readFromFileFailWithTypoInEdge() throws IOException {
        Graph ref = new DefaultGraph("edgeTypo");
        ref.setStrict(false);
        ref.setAutoCreate(true);
        ref.addNode("g").setAttribute(GraphFormat.ATTRIBUTE, 0);
        ref.addNode("h").setAttribute(GraphFormat.ATTRIBUTE, 0);
        ref.addEdge("edge6", "g", "h").setAttribute(GraphFormat.WEIGHT, 0);
        Graph test = GraphFormat.readFromFile(getTestResourcePathMac() + "graphWithTypoInEdge.grph", true);

        assertTrue(GraphUtils.equals(ref, test));
    }

    @Test
    public void readFromFileSuccessSimpleGraphNoWeightsUndirected() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphUndirectedWithMultipleEdgesAndLoop.grph", true);
        assertEquals(2, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertTrue(test.getNode("1").hasEdgeBetween("2"));
        assertTrue(test.getNode("1").hasEdgeBetween("3"));
        assertFalse(test.getNode("2").hasEdgeBetween("2"));
    }

    @Test
    public void readFromFileSuccessSimpleGraphNoWeightsDirected() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphDirectedWithMultipleEdgesAndLoop.grph", true);
        assertEquals(3, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertTrue(test.getNode("1").hasEdgeBetween("2"));
        assertTrue(test.getNode("1").hasEdgeBetween("3"));
        assertFalse(test.getNode("2").hasEdgeBetween("2"));
    }

    @Test
    public void readFromFileSuccessNotSimpleGraphNoWeightsDirected() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphDirectedWithMultipleEdgesAndLoop.grph", false);
        assertEquals(6, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(3, test.getNode("1").getLeavingEdgeSet().size());
        assertEquals(3, test.getNode("2").getLeavingEdgeSet().size());
        assertEquals(0, test.getNode("3").getLeavingEdgeSet().size());
        assertEquals(1, test.getNode("3").getEnteringEdgeSet().size());
    }

    @Test
    public void readFromFileSuccessNotSimpleGraphNoWeightsUndirected() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphUndirectedWithMultipleEdgesAndLoop.grph", false);
        assertEquals(6, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(5, test.getNode("1").getEdgeSet().size());
        assertEquals(5, test.getNode("2").getEdgeSet().size());
        assertEquals(1, test.getNode("3").getEdgeSet().size());
    }

    @Test
    public void readFromFileSuccessNotSimpleGraphUndirectedWeights() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphUndirectedWithMultipleEdgesAndLoopWithWeights.grph", false);
        assertEquals(6, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(5, test.getNode("1").getEdgeSet().size());
        assertEquals(5, test.getNode("2").getEdgeSet().size());
        assertEquals(1, test.getNode("3").getEdgeSet().size());
    }

    @Test
    public void readFromFileSuccessNotSimpleGraphDirectedWeights() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphDirectedWithMultipleEdgesAndLoopWithWeights.grph", false);
        assertEquals(6, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(5, test.getNode("1").getEdgeSet().size());
        assertEquals(5, test.getNode("2").getEdgeSet().size());
        assertEquals(1, test.getNode("3").getEdgeSet().size());
    }

    @Test
    public void readFromFileSuccessSimpleGraphUndirectedWeights() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphUndirectedWithMultipleEdgesAndLoopWithWeights.grph", true);
        assertEquals(2, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(2, test.getNode("1").getEdgeSet().size());
        assertEquals(1, test.getNode("2").getEdgeSet().size());
        assertEquals(1, test.getNode("3").getEdgeSet().size());
        assertEquals(20, (int) test.getNode("1").getEdgeBetween("2").getAttribute(GraphFormat.WEIGHT));
    }

    @Test
    public void readFromFileSuccessSimpleGraphDirectedWeights() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphDirectedWithMultipleEdgesAndLoopWithWeights.grph", true);
        assertEquals(3, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(2, test.getNode("1").getLeavingEdgeSet().size());
        assertEquals(1, test.getNode("2").getLeavingEdgeSet().size());
        assertEquals(0, test.getNode("3").getLeavingEdgeSet().size());

        Edge edge1_2 = test.getEdge("e2");
        Edge edge2_1 = test.getEdge("e3");
        assertNotNull(edge1_2);
        assertNotNull(edge2_1);
        assertEquals(20, (int) edge1_2.getAttribute(GraphFormat.WEIGHT));
        assertEquals(30, (int) edge2_1.getAttribute(GraphFormat.WEIGHT));
    }

    /**
     * Format richtig ohne optionale Daten
     *
     * @author FG
     */
    @Test
    public void readFromFileSuccessCorrectGraphWithOutOptions() {
        /*
        v1-v2;
        v2-v3;
        v3-v4;
        v1-v4;
        v4-v5;
        v5 -    v6;
        v6  - v7;
        v6 -v8;
         */
        Graph referenceGraph = new DefaultGraph("TestGraph_FormatRichtig_ohneOptionen");
        referenceGraph.setStrict(false);
        referenceGraph.setAutoCreate(true);
        referenceGraph.addEdge("edge1", "v1", "v2");
        referenceGraph.addEdge("edge2", "v2", "v3");
        referenceGraph.addEdge("edge3", "v3", "v4");
        referenceGraph.addEdge("edge4", "v1", "v4");
        referenceGraph.addEdge("edge5", "v4", "v5");
        referenceGraph.addEdge("edge6", "v5", "v6");
        referenceGraph.addEdge("edge7", "v6", "v7");
        referenceGraph.addEdge("edge8", "v6", "v8");
        referenceGraph.addNode("noEdgeNode");

        for (Node n : referenceGraph.getNodeSet()) {
            n.setAttribute("attribute", 0);
        }
        for (Edge e : referenceGraph.getEdgeSet()) {
            e.setAttribute("weight", 0);
        }

        String testfilePfad = getTestResourcePath() + "testfile_GraphFormat_correct_withoutOption.grph";

        Graph testGraph = null;
        try {
            testGraph = GraphFormat.readFromFile(testfilePfad, true);
        } catch (IOException fnfe) {
            fail(fnfe.getMessage());
        }

        assertTrue(GraphUtils.equals(referenceGraph, testGraph), "Graphen sind Ungleich!");
    }

    /**
     * Tests if the GraphFile with all Options is parsed correctly
     *
     * @author FG
     */
    @Test
    public void readFromFileSuccessGraphWithOptions() {

   /*
        #undirected:TestGraph_FormatRichtig_ohneOptionen;
        v1:1-v2:2 (karl)::568;
        v2-v3:3::99;
        v3-v4 (Susi);
         */
        Graph refGraph = new DefaultGraph("TestGraph_FormatRichtig_ohneOptionen");
        refGraph.addNode("v1").setAttribute(GraphFormat.ATTRIBUTE, 1);
        refGraph.addNode("v2").setAttribute(GraphFormat.ATTRIBUTE, 2);
        refGraph.addNode("noEdgeNode").setAttribute(GraphFormat.ATTRIBUTE, 2);
        refGraph.addEdge("karl", "v1", "v2").setAttribute(GraphFormat.WEIGHT, 568);

        refGraph.addNode("v3").setAttribute(GraphFormat.ATTRIBUTE, 3);
        refGraph.addEdge("edge2", "v2", "v3").setAttribute(GraphFormat.WEIGHT, 99);

        refGraph.addNode("v4").setAttribute(GraphFormat.ATTRIBUTE, 0);
        refGraph.addEdge("Susi", "v3", "v4").setAttribute(GraphFormat.WEIGHT, 0);


        Graph testGraph = null;
        try {

            String testfilePfad = getTestResourcePath() + "testfile_GraphFormat_correct_withOptions.grph";
            testGraph = GraphFormat.readFromFile(testfilePfad, true);
        } catch (IOException fnfe) {
            fail(fnfe.getMessage());
        }
        assertTrue(GraphUtils.equals(refGraph, testGraph), "Graphen sind Ungleich!");
    }

    /**
     * Tests if the reading methodes throwns an IllegalArgumentException, if the header ist broken.
     *
     * @author FG
     */
    @Test
    public void readFromFileFailReadBrokenHeader() {
        String testfilePfad = getTestResourcePath() + "testfile_GraphFormat_wrong_Header.grph";

        try {
            GraphFormat.readFromFile(testfilePfad, true);
        } catch (IOException fnfe) {
            fail("TestDatei Nicht Gefunden!");
        } catch (IllegalArgumentException iae) {
            //Test erfolgreich.
        }
    }

    @Test
    public void readFromFileFailTypoInNodeAttributeSyntax() throws IOException {
        Graph ref = new MultiGraph("readFromFileTypoInNodeAttribute");
        ref.setStrict(false);
        ref.setAutoCreate(true);
        ref.addNode("1").setAttribute(GraphFormat.ATTRIBUTE, 0);
        ref.addNode("2").setAttribute(GraphFormat.ATTRIBUTE, 0);
        ref.addNode("3").setAttribute(GraphFormat.ATTRIBUTE, 0);
        ref.addEdge("edge1", "1", "2", true).setAttribute(GraphFormat.WEIGHT, 0);
        ref.addEdge("edge2", "2", "3", true).setAttribute(GraphFormat.WEIGHT, 0);
        ref.addEdge("edge3", "3", "1", true).setAttribute(GraphFormat.WEIGHT, 0);
        Graph test = GraphFormat.readFromFile("src/test/resources/readFromFileTypoInNodeAttribute.grph", true);

        assertTrue(GraphUtils.equals(ref, test));
    }

    @Test
    public void readFromFileFailTypoInEdgeWeightSyntax() throws IOException {
        Graph ref = new MultiGraph("readFromFileTypoInEdgeWeight");
        ref.setStrict(false);
        ref.setAutoCreate(true);
        ref.addNode("1").setAttribute(GraphFormat.ATTRIBUTE, 0);
        ref.addNode("2").setAttribute(GraphFormat.ATTRIBUTE, 0);
        ref.addNode("3").setAttribute(GraphFormat.ATTRIBUTE, 0);
        ref.addEdge("edge1", "1", "2", true).setAttribute(GraphFormat.WEIGHT, 1);
        ref.addEdge("edge2", "2", "3", true).setAttribute(GraphFormat.WEIGHT, 2);
        ref.addEdge("edge3", "3", "1", true).setAttribute(GraphFormat.WEIGHT, 3);
        Graph test = GraphFormat.readFromFile("src/test/resources/readFromFIleTypoInEdgeWeight.grph", true);

        assertTrue(GraphUtils.equals(ref, test));
    }

    /* WRITE FILE */

    /**
     * Tests, if write-Methode throws expected IAE if graph is null.
     *
     * @author FG
     */
    @Test
    public void writeToFileFailNull() {
        Graph testGraph = null;
        String path = getTestResourcePath() + "tefile_nullGraph.grph";
        assertThrows(IllegalArgumentException.class, () -> GraphFormat.writeToFile(testGraph, path));
    }

    @Test
    public void readFromFileFailEmptyPath() {
        assertThrows(IllegalArgumentException.class, () -> GraphFormat.readFromFile(null, false));
        assertThrows(IllegalArgumentException.class, () -> GraphFormat.readFromFile("", false));
    }

    @Test
    public void writeToFileSuccessUndirected() throws IOException {
        String name = "writeToFileUndirected";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1", false);
        graph.addEdge("e2", "1", "3", false);
        graph.addEdge("e3", "0", "2", false);

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (Scanner scanner = new Scanner(new File(getTestResourcePath() + name + ".grph"))) {
            if (scanner.hasNext()) {
                String[] splitted = scanner.next().split(":");
                assertEquals("#undirected", splitted[0]);
            } else {
                fail();
            }
        } catch (IOException e) {
            fail();
        }
    }

    @Test
    public void writeToFileSuccessUndirectedInputGraph() throws IOException {
        String name = "graph02";
        Graph graph = GraphFormat.readFromFile("src/main/resources/graph_dateien/graph02.grph", true);
        int rows = 0;

        GraphFormat.writeToFile(graph, getTestResourcePathMac());

        try (Scanner scanner = new Scanner(new File(getTestResourcePathMac() + name + ".grph"))) {
            while (scanner.hasNext()) {
                if (scanner.next().contains(";")) {
                    rows += 1;
                }
            }
            assertEquals(31, rows); //Input minus loops and multi-edges
        } catch (IOException e) {
            fail();
        }
    }

    @Test
    public void writeToFileSuccessDirected() throws IOException {
        String name = "writeToFileDirected";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1", true);
        graph.addEdge("e2", "1", "3", true);
        graph.addEdge("e3", "0", "2", true);

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (Scanner scanner = new Scanner(new File(getTestResourcePath() + name + ".grph"))) {
            if (scanner.hasNext()) {
                String[] splitted = scanner.next().split(":");
                assertEquals("#directed", splitted[0]);
            } else {
                fail();
            }
        } catch (IOException e) {
            fail();
        }
    }

    @Test
    public void writeToFileFailMixedGraph() {
        String name = "writeToFileDirected";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1", true);
        graph.addEdge("e2", "1", "3", false);
        graph.addEdge("e3", "0", "2", true);
        String resourcePath = getTestResourcePath();

        assertThrows(IllegalArgumentException.class, () -> GraphFormat.writeToFile(graph, resourcePath));
    }

    @Test
    public void writeToFileSuccessEdgeWeight() throws IOException {
        String name = "writeToFileWithEdgeWeight";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1").setAttribute(GraphFormat.WEIGHT, 100);
        graph.addEdge("e2", "1", "3");
        graph.addEdge("e3", "0", "2").setAttribute(GraphFormat.WEIGHT, 50);

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (BufferedReader in = new BufferedReader(new FileReader(getTestResourcePathMac() + name + ".grph"))) {
            String line = in.readLine(); //ignore header
            List<String> lines = new ArrayList<>();
            while ((line = in.readLine()) != null) {
                lines.add(line);
            }

            assertEquals(3, lines.size());
            assertTrue(lines.contains("0-1 (e1)::100;"));
            assertTrue(lines.contains("1-3 (e2);"));
            assertTrue(lines.contains("0-2 (e3)::50;"));
        } catch (IOException e) {
            fail();
        }
    }

    @Test
    public void writeToFileSuccessNodesWithoutEdges() throws IOException {
        String name = "writeToFileNoEdges";
        Graph graph = new DefaultGraph(name);
        graph.addNode("0").setAttribute(GraphFormat.ATTRIBUTE, 10);
        graph.addNode("1");

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (BufferedReader in = new BufferedReader(new FileReader(getTestResourcePathMac() + name + ".grph"))) {
            String line = in.readLine(); //ignore header
            List<String> lines = new ArrayList<>();
            while ((line = in.readLine()) != null) {
                lines.add(line);
            }

            assertEquals(2, lines.size());
            assertTrue(lines.contains("0:10;"));
            assertTrue(lines.contains("1;"));
        } catch (IOException e) {
            fail();
        }
    }

    @Test
    public void writeToFileSuccessEmptyGraph() throws IOException {
        String name = "writeToFileEmptyGraph";
        Graph graph = new DefaultGraph(name);

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (BufferedReader in = new BufferedReader(new FileReader(getTestResourcePathMac() + name + ".grph"))) {
            String header = in.readLine(); //ignore header
            assertEquals("#undirected:writeToFileEmptyGraph;", header);
            assertNull(in.readLine());
        } catch (IOException e) {
            fail();
        }

    }

    @Test
    public void writeToFileSuccessWithNodeAttributes() throws IOException {
        String name = "writeToFileWithNodeAttributes";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addNode("0").setAttribute(GraphFormat.ATTRIBUTE, 17);
        graph.addNode("1").setAttribute(GraphFormat.ATTRIBUTE, 18);
        graph.addNode("2").setAttribute(GraphFormat.ATTRIBUTE, 19);
        graph.addNode("3").setAttribute(GraphFormat.ATTRIBUTE, 20);
        graph.addEdge("e1", "0", "1");
        graph.addEdge("e2", "1", "3");
        graph.addEdge("e3", "0", "2");
        GraphFormat.writeToFile(graph, getTestResourcePathMac());

        try (BufferedReader in = new BufferedReader(new FileReader(getTestResourcePathMac() + name + ".grph"))) {
            String line = in.readLine(); //ignore header
            List<String> lines = new ArrayList<>();
            while ((line = in.readLine()) != null) {
                lines.add(line);
            }

            assertEquals(3, lines.size());
            assertTrue(lines.contains("0:17-1:18 (e1);"));
            assertTrue(lines.contains("1:18-3:20 (e2);"));
            assertTrue(lines.contains("0:17-2:19 (e3);"));
        } catch (IOException e) {
            fail();
        }
    }

    @Test
    public void writeToFileSuccessWithoutNodeAttributes() throws IOException {
        String name = "writeToFileWithoutNodeAttributes";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addNode("0");
        graph.addNode("1");
        graph.addNode("2");
        graph.addNode("3");
        graph.addEdge("e1", "0", "1");
        graph.addEdge("e2", "1", "3");
        graph.addEdge("e3", "0", "2");
        GraphFormat.writeToFile(graph, getTestResourcePathMac());

        try (BufferedReader in = new BufferedReader(new FileReader(getTestResourcePathMac() + name + ".grph"))) {
            String line = in.readLine(); //ignore header
            List<String> lines = new ArrayList<>();
            while ((line = in.readLine()) != null) {
                lines.add(line);
            }

            assertEquals(3, lines.size());
            assertTrue(lines.contains("0-1 (e1);"));
            assertTrue(lines.contains("1-3 (e2);"));
            assertTrue(lines.contains("0-2 (e3);"));
        } catch (IOException e) {
            fail();
        }
    }

}
