package gkap.aufgabe01;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.DefaultGraph;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class GraphFormatTests {

    private String getTestResourcePath() {
        Path resourceDirectory = Paths.get("src", "test", "resources");
        String absolutePath = resourceDirectory.toFile().getAbsolutePath();
        return absolutePath + FileSystems.getDefault().getSeparator();
    }

    private String getTestResourcePathMac() {
        Path resourceDirectory = Paths.get("src", "test", "resources");
        String absolutePath = resourceDirectory.toFile().getAbsolutePath();
        return absolutePath + "/";
    }

    /* Test 1: Read graph from file */

    /**
     * ÄK1: Simple Graph with no optional fields.
     * Expected Behavior: Creates a Graph in which all nodes and edges have the default attribute "0".
     */
    @Test
    void readFromFileSuccessCorrectGraphWithOutOptions() {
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
     * ÄK2: Simple Graph with optional fields.
     * Expected Behavior: Creates a Graph in which all nodes and edges have their given attribute.
     */
    @Test
    void readFromFileSuccessGraphWithOptions() {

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
     * ÄK3 (1): Directed Graph with multiple edges and loops read as simple graph.
     * Expected Behavior: Reads graph as simple graph, meaning loops and multiple edges are ignored, inverse edges are kept.
     */
    @Test
    void readFromFileSuccessSimpleGraphNoWeightsDirected() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphDirectedWithMultipleEdgesAndLoop.grph", true);
        assertEquals(3, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertTrue(test.getNode("1").hasEdgeBetween("2"));
        assertTrue(test.getNode("1").hasEdgeBetween("3"));
        assertFalse(test.getNode("2").hasEdgeBetween("2"));
    }

    /**
     * ÄK3 (1): Directed Graph with multiple edges and loops read as simple graph with weights.
     * Expected Behavior: Reads graph as simple graph, meaning loops and multiple edges are ignored, inverse edges are kept.
     * Edge with smallest weight is kept.
     */
    @Test
    void readFromFileSuccessSimpleGraphDirectedWeights() throws IOException {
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
     * ÄK3 (2): Undirected Graph with multiple edges and loops read as simple graph with weights.
     * Expected Behavior: Reads graph as simple graph, meaning loops and multiple edges are ignored.
     * Edge with smallest weight is kept.
     */
    @Test
    void readFromFileSuccessSimpleGraphUndirectedWeights() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphUndirectedWithMultipleEdgesAndLoopWithWeights.grph", true);
        assertEquals(2, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(2, test.getNode("1").getEdgeSet().size());
        assertEquals(1, test.getNode("2").getEdgeSet().size());
        assertEquals(1, test.getNode("3").getEdgeSet().size());
        assertEquals(20, (int) test.getNode("1").getEdgeBetween("2").getAttribute(GraphFormat.WEIGHT));
    }

    /**
     * ÄK3 (2): Undirected Graph with multiple edges and loops read as simple graph.
     * Expected Behavior: Reads graph as simple graph, meaning loops and multiple edges are ignored.
     */
    @Test
    void readFromFileSuccessSimpleGraphUndirectedNoWeights() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphUndirectedWithMultipleEdgesAndLoop.grph", true);
        assertEquals(2, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertTrue(test.getNode("1").hasEdgeBetween("2"));
        assertTrue(test.getNode("1").hasEdgeBetween("3"));
        assertFalse(test.getNode("2").hasEdgeBetween("2"));
    }

    /**
     * ÄK4 (1): Directed Graph with multiple edges and loops not read as simple graph.
     * Expected Behavior: Reads graph with all edges.
     */
    @Test
    void readFromFileSuccessNotSimpleGraphDirectedNoWeights() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphDirectedWithMultipleEdgesAndLoop.grph", false);
        assertEquals(6, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(3, test.getNode("1").getLeavingEdgeSet().size());
        assertEquals(3, test.getNode("2").getLeavingEdgeSet().size());
        assertEquals(0, test.getNode("3").getLeavingEdgeSet().size());
        assertEquals(1, test.getNode("3").getEnteringEdgeSet().size());
    }

    /**
     * ÄK4 (1): Directed Graph with multiple edges and loops with weights not read as simple graph.
     * Expected Behavior: Reads graph with all edges.
     */
    @Test
    void readFromFileSuccessNotSimpleGraphDirectedWeights() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphDirectedWithMultipleEdgesAndLoopWithWeights.grph", false);
        assertEquals(6, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(5, test.getNode("1").getEdgeSet().size());
        assertEquals(5, test.getNode("2").getEdgeSet().size());
        assertEquals(1, test.getNode("3").getEdgeSet().size());
    }

    /**
     * ÄK4 (2): Undirected Graph with multiple edges and loops not read as simple graph.
     * Expected Behavior: Reads graph with all edges.
     */
    @Test
    void readFromFileSuccessNotSimpleGraphNoWeightsUndirected() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphUndirectedWithMultipleEdgesAndLoop.grph", false);
        assertEquals(6, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(5, test.getNode("1").getEdgeSet().size());
        assertEquals(5, test.getNode("2").getEdgeSet().size());
        assertEquals(1, test.getNode("3").getEdgeSet().size());
    }

    /**
     * ÄK4 (2): Undirected Graph with multiple edges and loops with weights not read as simple graph.
     * Expected Behavior: Reads graph with all edges.
     */
    @Test
    void readFromFileSuccessNotSimpleGraphUndirectedWeights() throws IOException {
        Graph test = GraphFormat.readFromFile(getTestResourcePath() + "graphUndirectedWithMultipleEdgesAndLoopWithWeights.grph", false);
        assertEquals(6, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(5, test.getNode("1").getEdgeSet().size());
        assertEquals(5, test.getNode("2").getEdgeSet().size());
        assertEquals(1, test.getNode("3").getEdgeSet().size());
    }

    /**
     * ÄK5: Broken Header Fail
     * Expected Behavior: Throws Exception for failed format.
     */
    @Test
    void readFromFileFailReadBrokenHeader() {
        String testfilePfad = getTestResourcePath() + "testfile_GraphFormat_wrong_Header.grph";
        assertThrows(IllegalArgumentException.class, () -> GraphFormat.readFromFile(testfilePfad, true));
    }

    /**
     * ÄK6 (1): Line format fail with node syntax error
     * Expected Behavior: Skips lines with syntax error.
     */
    @Test
    void readFromFileFailTypoInNodeAttributeSyntax() throws IOException {
        Graph ref = new DefaultGraph("readFromFileTypoInNodeAttribute");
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

    /**
     * ÄK6 (2): Line Format Fail with edge weight syntax error
     * Expected Behavior: Skips lines with syntax error.
     */
    @Test
    void readFromFileFailTypoInEdgeWeightSyntax() throws IOException {
        Graph ref = new DefaultGraph("readFromFileTypoInEdgeWeight");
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

    /**
     * ÄK6 (3): Line Format wrong with Typo in edge (e, e), (e)(e)
     * Expected Behavior: Skips lines with syntax error.
     */
    @Test
    void readFromFileFailWithTypoInEdge() throws IOException {
        Graph ref = new DefaultGraph("edgeTypo");
        ref.setStrict(false);
        ref.setAutoCreate(true);
        ref.addNode("g").setAttribute(GraphFormat.ATTRIBUTE, 0);
        ref.addNode("h").setAttribute(GraphFormat.ATTRIBUTE, 0);
        ref.addEdge("edge6", "g", "h").setAttribute(GraphFormat.WEIGHT, 0);
        Graph test = GraphFormat.readFromFile(getTestResourcePathMac() + "graphWithTypoInEdge.grph", true);

        assertTrue(GraphUtils.equals(ref, test));
    }

    /* Test 2: Writing Graphs to file */

    /**
     * ÄK1: directed graph
     * Expected Behavior: "#directed:name;" in header.
     */
    @Test
    void writeToFileSuccessDirected() throws IOException {
        String name = "writeToFileSuccessDirected";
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

    /**
     * ÄK2: undirected graph
     * Expected Behavior: "#undirected:name;" in header.
     */
    @Test
    void writeToFileSuccessUndirected() throws IOException {
        String name = "writeToFileSuccessUndirected";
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

    /**
     * ÄK3 (1): Graph without edges
     * Expected Behavior: "node;" for each line except header.
     */
    @Test
    void writeToFileSuccessNodesWithoutEdges() throws IOException {
        String name = "writeToFileSuccessNodesWithoutEdges";
        Graph graph = new DefaultGraph(name);
        graph.addNode("0").setAttribute(GraphFormat.ATTRIBUTE, 10);
        graph.addNode("1");

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (BufferedReader in = new BufferedReader(new FileReader(getTestResourcePathMac() + name + ".grph"))) {
            in.readLine(); //ignore header
            List<String> lines = new ArrayList<>();
            String line;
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

    /**
     * ÄK3 (2): Graph without node attributes
     * Expected Behavior: "node-node (edge);" for each line except header.
     */
    @Test
    void writeToFileSuccessWithoutNodeAttributes() throws IOException {
        String name = "writeToFileSuccessWithoutNodeAttributes";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addNode("0");
        graph.addNode("1");
        GraphFormat.writeToFile(graph, getTestResourcePathMac());

        try (BufferedReader in = new BufferedReader(new FileReader(getTestResourcePathMac() + name + ".grph"))) {
            in.readLine(); //ignore header
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = in.readLine()) != null) {
                lines.add(line);
            }
            assertEquals(2, lines.size());
            assertTrue(lines.contains("0;"));
            assertTrue(lines.contains("1;"));
        } catch (IOException e) {
            fail();
        }
    }

    /**
     * ÄK3 (3): Graph with edges but no edge weight.
     * Expected Behavior: "node-node (e);" for each edge.
     */
    @Test
    void writeToFileSuccessWithoutEdgeWeight() throws IOException {
        String name = "writeToFileSuccessWithoutEdgeWeight";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1");
        graph.addEdge("e2", "1", "3");
        graph.addEdge("e3", "0", "2");

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (BufferedReader in = new BufferedReader(new FileReader(getTestResourcePathMac() + name + ".grph"))) {
            in.readLine(); //ignore header
            List<String> lines = new ArrayList<>();
            String line;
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

    /**
     * ÄK4 (1): Graph with optional field edge weight.
     * Expected Behavior: "node-node (e)::weight" for each edge with weight.
     */
    @Test
    void writeToFileSuccessEdgeWeight() throws IOException {
        String name = "writeToFileSuccessEdgeWeight";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1").setAttribute(GraphFormat.WEIGHT, 100);
        graph.addEdge("e2", "1", "3").setAttribute(GraphFormat.WEIGHT, 40);
        graph.addEdge("e3", "0", "2").setAttribute(GraphFormat.WEIGHT, 50);

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (BufferedReader in = new BufferedReader(new FileReader(getTestResourcePathMac() + name + ".grph"))) {
            in.readLine(); //ignore header
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = in.readLine()) != null) {
                lines.add(line);
            }

            assertEquals(3, lines.size());
            assertTrue(lines.contains("0-1 (e1)::100;"));
            assertTrue(lines.contains("1-3 (e2)::40;"));
            assertTrue(lines.contains("0-2 (e3)::50;"));
        } catch (IOException e) {
            fail();
        }
    }

    /**
     * ÄK4 (2): Graph with optional field node attribute.
     * Expected Behavior: "node-node (e)::weight" for each edge with weight.
     */
    @Test
    void writeToFileSuccessWithNodeAttributes() throws IOException {
        String name = "writeToFileSuccessWithNodeAttributes";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addNode("0").setAttribute(GraphFormat.ATTRIBUTE, 17);
        graph.addNode("1").setAttribute(GraphFormat.ATTRIBUTE, 18);
        GraphFormat.writeToFile(graph, getTestResourcePathMac());

        try (BufferedReader in = new BufferedReader(new FileReader(getTestResourcePathMac() + name + ".grph"))) {
            in.readLine(); //ignore header
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = in.readLine()) != null) {
                lines.add(line);
            }

            assertEquals(2, lines.size());
            assertTrue(lines.contains("0:17;"));
            assertTrue(lines.contains("1:18;"));
        } catch (IOException e) {
            fail();
        }
    }

    /**
     * ÄK5 (1): graph is null
     * Expected Behavior: Throws Exception for failed precondition.
     */
    @Test
    void writeToFileFailNull() {
        String path = getTestResourcePath() + "tefile_nullGraph.grph";
        assertThrows(IllegalArgumentException.class, () -> GraphFormat.writeToFile(null, path));
    }

    /**
     * ÄK5 (2): mixed graph
     * Expected Behavior: Throws Exception for failed precondition.
     */
    @Test
    void writeToFileFailMixedGraph() {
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

    /* Example Graphs */

    @Test
    void readExampleGraph02() throws IOException {
        Graph graph = GraphFormat.readFromFile("src/main/resources/gkap/graph02.grph", false);
        assertTrue(GraphUtils.isUndirected(graph));
        assertEquals(39, graph.getEdgeCount());
        assertEquals(11, graph.getNodeCount());
    }

    /**
     * Nodes: no syntax errors, with edge weights
     */
    @Test
    void readExampleGraph04() throws IOException {
        Graph graph = GraphFormat.readFromFile("src/main/resources/gkap/graph04.grph", false);
        assertTrue(GraphUtils.isDirected(graph));
        assertEquals(23, graph.getEdgeCount());
        assertEquals(10, graph.getNodeCount());
    }

    /**
     * Note: with syntax errors.
     */
    @Test
    void readExampleGraph05() throws IOException {
        Graph graph = GraphFormat.readFromFile("src/main/resources/gkap/graph05.grph", false);
        assertTrue(GraphUtils.isDirected(graph));
        assertEquals(20, graph.getEdgeCount());
        assertEquals(7, graph.getNodeCount());
    }

    /**
     * Note: Contains edges with same Id. Tests assigning unique ids for edges.
     */
    @Test
    void readExampleGraph06() throws IOException {
        Graph graph = GraphFormat.readFromFile("src/main/resources/gkap/graph06.grph", false);
        assertTrue(GraphUtils.isDirected(graph));
        assertEquals(15, graph.getEdgeCount());
        assertEquals(11, graph.getNodeCount());
        assertEquals("3", graph.getEdge("f").getSourceNode().getId());
        assertEquals("8", graph.getEdge("f").getTargetNode().getId());
        assertEquals("4", graph.getEdge("edge7").getSourceNode().getId());
        assertEquals("8", graph.getEdge("edge7").getTargetNode().getId());
        assertEquals("5", graph.getEdge("edge8").getSourceNode().getId());
        assertEquals("2", graph.getEdge("edge8").getTargetNode().getId());
        assertEquals("3", graph.getEdge("edge9").getSourceNode().getId());
        assertEquals("4", graph.getEdge("edge9").getTargetNode().getId());
    }

    /**
     * Note: with syntax errors
     */
    @Test
    void readExampleGraph09() throws IOException {
        Graph graph = GraphFormat.readFromFile("src/main/resources/gkap/graph09.grph", false);
        assertTrue(GraphUtils.isUndirected(graph));
        assertEquals(36, graph.getEdgeCount());
        assertEquals(12, graph.getNodeCount());
    }

    @Test
    void readThanWriteExampleGraph() throws IOException {
        String name = "graph02";
        Graph graph = GraphFormat.readFromFile("src/main/resources/gkap/graph02.grph", true);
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

}
