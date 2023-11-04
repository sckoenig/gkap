package gkap.aufgabe01;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.DefaultGraph;
import org.graphstream.graph.implementations.MultiGraph;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class GraphFormatTests {

    private String getTestResourcePath(){
        Path resourceDirectory = Paths.get("src","test","resources");
        String absolutePath = resourceDirectory.toFile().getAbsolutePath();
        return absolutePath + "\\";
    }

    /* READ FILE */
    @Test
    public void readFromFileWithTypoInEdge() throws FileNotFoundException {
        Graph ref = new DefaultGraph("edgeTypo");
        ref.setStrict(false);
        ref.setAutoCreate(true);
        ref.addNode("g").setAttribute(GraphFormat.ATTRIBUTE, 0);
        ref.addNode("h").setAttribute(GraphFormat.ATTRIBUTE, 0);
        ref.addEdge("edge6", "g", "h").setAttribute(GraphFormat.WEIGHT, 0);
        Graph test = GraphFormat.readGraphFromFile(getTestResourcePath()+"graphWithTypoInEdge.grph");

        assertTrue(GraphUtils.equals(ref, test));
    }

    /**
     * Format richtig ohne optionale Daten
     * @author FG
     */
    @Test
    public void TestReadcorrectGraphWithOutOptions()
    {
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
        referenceGraph.setAutoCreate( true );
        referenceGraph.addEdge("edge1","v1","v2");
        referenceGraph.addEdge("edge2","v2","v3");
        referenceGraph.addEdge("edge3","v3","v4");
        referenceGraph.addEdge("edge4","v1","v4");
        referenceGraph.addEdge("edge5","v4","v5");
        referenceGraph.addEdge("edge6","v5","v6");
        referenceGraph.addEdge("edge7","v6","v7");
        referenceGraph.addEdge("edge8","v6","v8");

        for (Node n: referenceGraph.getNodeSet()) {
            n.setAttribute("attribute",0);
        }
        for (Edge e: referenceGraph.getEdgeSet()) {
            e.setAttribute("weight",0);
        }

        String testfilePfad =getTestResourcePath()+"testfile_GraphFormat_correct_withoutOption.grph" ;//EinlesenTests.class.getResource("testfile_GraphFormat_correct_withoutOption.grph").getPath();

        Graph testGraph=null;
        try {
            testGraph = GraphFormat.readGraphFromFile(testfilePfad);
        }catch (FileNotFoundException fnfe){
            fail(fnfe.getMessage());
        }

        assertTrue(GraphUtils.equals(referenceGraph,testGraph),"Graphen sind Ungleich!");

    }

    /**
     * Tests if the GraphFile with all Options is parsed correctly
     * @author FG
     */
    @Test
    public void TestReadcorrectGraphWithOptions(){

   /*
        #undirected:TestGraph_FormatRichtig_ohneOptionen;
        v1:1-v2:2 (karl)::568;
        v2-v3:3::99;
        v3-v4 (Susi);
         */
        Graph refGraph = new DefaultGraph("TestGraph_FormatRichtig_ohneOptionen");
        refGraph.addNode("v1").setAttribute(GraphFormat.ATTRIBUTE,1);
        refGraph.addNode("v2").setAttribute(GraphFormat.ATTRIBUTE,2);
        refGraph.addEdge("karl","v1","v2").setAttribute(GraphFormat.WEIGHT,568);

        refGraph.addNode("v3").setAttribute(GraphFormat.ATTRIBUTE,3);
        refGraph.addEdge("edge2","v2","v3").setAttribute(GraphFormat.WEIGHT,99);

        refGraph.addNode("v4").setAttribute(GraphFormat.ATTRIBUTE,0);
        refGraph.addEdge("Susi","v3","v4").setAttribute(GraphFormat.WEIGHT,0);


        Graph testGraph=null;
        try {

            String testfilePfad = getTestResourcePath()+"testfile_GraphFormat_correct_withOptions.grph";
            testGraph = GraphFormat.readGraphFromFile(testfilePfad);
        }catch (FileNotFoundException fnfe){
            fail(fnfe.getMessage());
        }
        assertTrue(GraphUtils.equals(refGraph,testGraph),"Graphen sind Ungleich!");
    }

    /**
     * Tests if the reading methodes throwns an IllegalArgumentException, if the header ist broken.
     * @author FG
     */
    @Test
    public void testReadBrokenHeader(){
        String testfilePfad = getTestResourcePath()+"testfile_GraphFormat_wrong_Header.grph";

        try{
            GraphFormat.readGraphFromFile(testfilePfad);
        }catch(FileNotFoundException fnfe){
            fail("TestDatei Nicht Gefunden!");
        }
        catch(IllegalArgumentException iae){
            return; // Test erfolgreich.
        }


    }

    /* WRITE FILE */

    @Test
    public void writeToFileUndirected() throws IOException {
        String name = "writeToFileUndirected";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1", false);
        graph.addEdge("e2", "1", "3", false);
        graph.addEdge("e3", "0", "2", false);

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (Scanner scanner = new Scanner(new File(getTestResourcePath()+name+".grph"))) {
            if (scanner.hasNext()){
                String[] splitted = scanner.next().split(":");
                assertEquals("#undirected", splitted[0]);
            } else {
                fail();
            }
        } catch (IOException e){
            fail();
        }
    }

    @Test
    public void writeToFileDirected() throws IOException {
        String name = "writeToFileDirected";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1", true);
        graph.addEdge("e2", "1", "3", true);
        graph.addEdge("e3", "0", "2", true);

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (Scanner scanner = new Scanner(new File(getTestResourcePath()+name+".grph"))) {
            if (scanner.hasNext()){
                String[] splitted = scanner.next().split(":");
                assertEquals("#directed", splitted[0]);
            } else {
                fail();
            }
        } catch (IOException e){
            fail();
        }
    }

    @Test
    public void writeToFileMixedGraph() {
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
    public void writeToFileEdgeWeight() throws IOException {
        String name = "writeToFileWithEdgeWeight";
        Graph graph = new DefaultGraph(name);
        graph.setStrict(false);
        graph.setAutoCreate(true);
        graph.addEdge("e1", "0", "1").setAttribute(GraphFormat.WEIGHT, 100);
        graph.addEdge("e2", "1", "3");
        graph.addEdge("e3", "0", "2").setAttribute(GraphFormat.WEIGHT, 50);;

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (Scanner scanner = new Scanner(new File(getTestResourcePath()+name+".grph"))) {
            scanner.useDelimiter(GraphFormat.DELIMITER);
            if (scanner.hasNext()) scanner.next(); //ignore header

            List<String> lines = new ArrayList<>();
            while (scanner.hasNext()){
                lines.add(scanner.next());
            }

            if (lines.size() !=3){
                fail();
            }
            assertEquals("0-1 (e1)::100", lines.get(0));
            assertEquals("1-3 (e2)", lines.get(1));
            assertEquals("0-2 (e3)::50", lines.get(2));

        } catch (IOException e){
            fail();
        }
    }

    @Test
    public void writeToFileNodesWithoutEdges() throws IOException {
        String name = "writeToFileNoEdges";
        Graph graph = new DefaultGraph(name);
        graph.addNode("0").setAttribute(GraphFormat.ATTRIBUTE, 10);
        graph.addNode("1");

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (Scanner scanner = new Scanner(new File(getTestResourcePath()+name+".grph"))) {
            scanner.useDelimiter(GraphFormat.DELIMITER);
            if (scanner.hasNext()) scanner.next(); //ignore header

            List<String> lines = new ArrayList<>();
            while (scanner.hasNext()){
                lines.add(scanner.next());
            }

            if (lines.size() != 2){
                fail();
            }
            assertEquals("0:10", lines.get(0));
            assertEquals("1", lines.get(1));

        } catch (IOException e){
            fail();
        }
    }

    @Test
    public void writeToFileEmptyGraph() throws IOException {
        String name = "writeToFileEmptyGraph";
        Graph graph = new DefaultGraph(name);

        GraphFormat.writeToFile(graph, getTestResourcePath());

        try (Scanner scanner = new Scanner(new File(getTestResourcePath()+name+".grph"))) {
            scanner.useDelimiter(GraphFormat.DELIMITER);
            if (scanner.hasNext()){
                String header = scanner.next();
                assertEquals("#undirected:writeToFileEmptyGraph", header);
                if (scanner.hasNext()) fail();
            } else {
                fail();
            }
        } catch (IOException e){
            fail();
        }
    }

}
