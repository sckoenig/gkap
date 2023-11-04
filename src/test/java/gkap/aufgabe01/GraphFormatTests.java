package gkap.aufgabe01;

import org.apache.commons.math3.stat.inference.GTest;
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

    private String getTestResourcePathMac(){
        Path resourceDirectory = Paths.get("src","test","resources");
        String absolutePath = resourceDirectory.toFile().getAbsolutePath();
        return absolutePath + "/";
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
        Graph test = GraphFormat.readGraphFromFile(getTestResourcePath()+"graphWithTypoInEdge.grph", true);

        assertTrue(GraphUtils.equals(ref, test));
    }

    @Test
    public void readFromFileSimpleGraphNoWeightsUndirected() throws FileNotFoundException {
        Graph test = GraphFormat.readGraphFromFile(getTestResourcePath()+"graphUndirectedWithMultipleEdgesAndLoop.grph", true);
        assertEquals(2, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertTrue(test.getNode("1").hasEdgeBetween("2"));
        assertTrue(test.getNode("1").hasEdgeBetween("3"));
        assertFalse(test.getNode("2").hasEdgeBetween("2"));
    }

    @Test
    public void readFromFileSimpleGraphNoWeightsDirected() throws FileNotFoundException {
        Graph test = GraphFormat.readGraphFromFile(getTestResourcePath()+"graphDirectedWithMultipleEdgesAndLoop.grph", true);
        assertEquals(3, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertTrue(test.getNode("1").hasEdgeBetween("2"));
        assertTrue(test.getNode("1").hasEdgeBetween("3"));
        assertFalse(test.getNode("2").hasEdgeBetween("2"));
    }

    @Test
    public void readFromFileNotSimpleGraphDirected() throws FileNotFoundException {
        Graph test = GraphFormat.readGraphFromFile(getTestResourcePath()+"graphDirectedWithMultipleEdgesAndLoop.grph", false);
        assertEquals(6, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(3, test.getNode("1").getLeavingEdgeSet().size());
        assertEquals(3, test.getNode("2").getLeavingEdgeSet().size());
        assertEquals(0, test.getNode("3").getLeavingEdgeSet().size());
        assertEquals(1, test.getNode("3").getEnteringEdgeSet().size());
    }

    @Test
    public void readFromFileNotSimpleGraphUndirected() throws FileNotFoundException {
        Graph test = GraphFormat.readGraphFromFile(getTestResourcePath()+"graphUndirectedWithMultipleEdgesAndLoop.grph", false);
        assertEquals(6, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(5, test.getNode("1").getEdgeSet().size());
        assertEquals(5, test.getNode("2").getEdgeSet().size());
        assertEquals(1, test.getNode("3").getEdgeSet().size());
    }

    @Test
    public void readFromFileNotSimpleGraphUndirectedWeights() throws FileNotFoundException {
        Graph test = GraphFormat.readGraphFromFile(getTestResourcePath()+"graphUndirectedWithMultipleEdgesAndLoopWithWeights.grph", false);
        assertEquals(6, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(5, test.getNode("1").getEdgeSet().size());
        assertEquals(5, test.getNode("2").getEdgeSet().size());
        assertEquals(1, test.getNode("3").getEdgeSet().size());
    }

    @Test
    public void readFromFileNotSimpleGraphDirectedWeights() throws FileNotFoundException {
        Graph test = GraphFormat.readGraphFromFile(getTestResourcePath()+"graphDirectedWithMultipleEdgesAndLoopWithWeights.grph", false);
        assertEquals(6, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(5, test.getNode("1").getEdgeSet().size());
        assertEquals(5, test.getNode("2").getEdgeSet().size());
        assertEquals(1, test.getNode("3").getEdgeSet().size());
    }

    @Test
    public void readFromFileSimpleGraphUndirectedWeights() throws FileNotFoundException {
        Graph test = GraphFormat.readGraphFromFile(getTestResourcePath()+"graphUndirectedWithMultipleEdgesAndLoopWithWeights.grph", true);
        assertEquals(2, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(2, test.getNode("1").getEdgeSet().size());
        assertEquals(1, test.getNode("2").getEdgeSet().size());
        assertEquals(1, test.getNode("3").getEdgeSet().size());
        assertEquals(20, (int) test.getNode("1").getEdgeBetween("2").getAttribute(GraphFormat.WEIGHT));
    }

    @Test
    public void readFromFileSimpleGraphDirectedWeights() throws FileNotFoundException {
        Graph test = GraphFormat.readGraphFromFile(getTestResourcePath()+"graphDirectedWithMultipleEdgesAndLoopWithWeights.grph", true);
        assertEquals(3, test.getEdgeCount());
        assertEquals(3, test.getNodeCount());
        assertEquals(2, test.getNode("1").getLeavingEdgeSet().size());
        assertEquals(1, test.getNode("2").getLeavingEdgeSet().size());
        assertEquals(0, test.getNode("3").getLeavingEdgeSet().size());

        Edge edge1_2 = test.getEdge("e2");
        Edge edge2_1= test.getEdge("e3");
        assertNotNull(edge1_2);
        assertNotNull(edge2_1);
        assertEquals(20, (int) edge1_2.getAttribute(GraphFormat.WEIGHT));
        assertEquals(30, (int) edge2_1.getAttribute(GraphFormat.WEIGHT));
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
        referenceGraph.addNode("noEdgeNode");

        for (Node n: referenceGraph.getNodeSet()) {
            n.setAttribute("attribute",0);
        }
        for (Edge e: referenceGraph.getEdgeSet()) {
            e.setAttribute("weight",0);
        }

        String testfilePfad =getTestResourcePath()+"testfile_GraphFormat_correct_withoutOption.grph" ;//EinlesenTests.class.getResource("testfile_GraphFormat_correct_withoutOption.grph").getPath();

        Graph testGraph=null;
        try {
            testGraph = GraphFormat.readGraphFromFile(testfilePfad, true);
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
        refGraph.addNode("noEdgeNode").setAttribute(GraphFormat.ATTRIBUTE, 2);
        refGraph.addEdge("karl","v1","v2").setAttribute(GraphFormat.WEIGHT,568);

        refGraph.addNode("v3").setAttribute(GraphFormat.ATTRIBUTE,3);
        refGraph.addEdge("edge2","v2","v3").setAttribute(GraphFormat.WEIGHT,99);

        refGraph.addNode("v4").setAttribute(GraphFormat.ATTRIBUTE,0);
        refGraph.addEdge("Susi","v3","v4").setAttribute(GraphFormat.WEIGHT,0);


        Graph testGraph=null;
        try {

            String testfilePfad = getTestResourcePath()+"testfile_GraphFormat_correct_withOptions.grph";
            testGraph = GraphFormat.readGraphFromFile(testfilePfad, true);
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
            GraphFormat.readGraphFromFile(testfilePfad, true);
        }catch(FileNotFoundException fnfe){
            fail("TestDatei Nicht Gefunden!");
        }
        catch(IllegalArgumentException iae){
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
        Graph test = GraphFormat.readGraphFromFile("src/test/resources/readFromFileTypoInNodeAttribute.grph", true);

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
        Graph test = GraphFormat.readGraphFromFile("src/test/resources/readFromFIleTypoInEdgeWeight.grph", true);

        assertTrue(GraphUtils.equals(ref, test));
    }

    /**
     * Tests, if write-Methode throws expected IAE if graph is null.
     * @author FG
     */
    @Test
    public void testWriteNullGraph(){
        Graph testGraph = null;

        try{
            GraphFormat.writeToFile(testGraph,getTestResourcePath()+"tefile_nullGraph.grph");
        } catch(IllegalArgumentException iae        ){
            return; //Test erfolgreich, erwartete Execption wurde geworfen.
        } catch (IOException ioe){
            fail(ioe.getMessage());
        }
        fail();
    }

    /**
     * This methode compares the subject-graph to referencegraph.
     * Based on the graph-ID, the Edgeset,Nodeset and Graph-Type it evaluates if the graphs are equal.
     * @author FG
     * @param ref - reference graph
     * @param sub - subject graph
     * @return true if graphtype, graph-ID, Egdeset and Nodeset are equals.
     */
    private static boolean compareGraphs(Graph ref, Graph sub){
        // Schließe null aus.
        if(ref==null||sub==null){return false;}
        // stelle sicher, dass die graphen von der selben Klasse sind
        if(!(sub.getClass() == ref.getClass())){return false;}


        if(! sub.getId().equals(ref.getId())) return false; // Haben die graphen die selbe ID?
        if(! (sub.getEdgeCount()==ref.getEdgeCount())) return false; // Haben sie gleich viele Kanten?
        if(! (sub.getNodeCount()==ref.getNodeCount())) return false; // Haben sie gleich viele Knoten

        //Vergleiche die Knoten und Attribute
        String refGraphString = ref.getNodeSet().stream().map(x->x.toString()+" Attribute:"+x.getAttribute("attribute")).collect(Collectors.joining(" "));
        String subGraphString = sub.getNodeSet().stream().map(x->x.toString()+" Attribute:"+x.getAttribute("attribute")).collect(Collectors.joining(" "));
        if(!refGraphString.equals(subGraphString)){return false;}

        //Vergleiche die Kanten und gewichte
        refGraphString = ref.getEdgeSet().stream().map(x->x.toString()+" Weight:"+x.getAttribute("weight")).collect(Collectors.joining(" "));
        subGraphString = sub.getEdgeSet().stream().map(x->x.toString()+" Weight:"+x.getAttribute("weight")).collect(Collectors.joining(" "));
        if(!refGraphString.equals(subGraphString)){return false;}

//
//        for(Node n: ref.getNodeSet()){
//            if(!sub.getEdgeSet().contains(n.getId())){
//                return false; // in ref gibt es einen knoten den es nicht in sub gibt.
//            }else{
//                if(n.getAttribute("attribute").equals(sub.getNode(n.getId()).getAttribute("attribute"))){
//                    return false; // Es gibt in sub den selben knoten wie in ref, aber die attribute unterscheiden sich.
//                }
//            }
//        }
//        //gegenprobe ist in sub etwas was es nicht in ref gibt?
//        for(Node n: sub.getNodeSet()){
//            if(!ref.getNodeSet().contains(n)){
//                return false; // in ref gibt es einen knoten den es nicht in sub gibt.
//            }else{
//                if(n.getAttribute("attribute").equals(ref.getNode(n.getId()).getAttribute("attribute"))){
//                    return false; // Es gibt in sub den selben knoten wie in ref, aber die attribute unterscheiden sich.
//                }
//            }
//        }
//
//        //passen die EgdeSet-von ref und sub zusammen.
//        for(Edge e: ref.getEdgeSet()){
//            if(!sub.getEdgeSet().contains(e)){
//                return false; // in ref gibt es einen knoten den es nicht in sub gibt.
//            }else{
//                if(e.getAttribute("weight").equals(sub.getNode(e.getId()).getAttribute("weight"))){
//                    return false; // Es gibt in sub den selben knoten wie in ref, aber die attribute unterscheiden sich.
//                }
//            }
//        }
//        //gegenprobe passen die EgdeSet-von sub und ref zusammen.
//        for(Edge e: sub.getEdgeSet()){
//            if(!ref.getEdgeSet().contains(e)){
//                return false; // in ref gibt es einen knoten den es nicht in sub gibt.
//            }else{
//                if(e.getAttribute("weight").equals(ref.getNode(e.getId()).getAttribute("weight"))){
//                    return false; // Es gibt in sub den selben knoten wie in ref, aber die attribute unterscheiden sich.
//                }
//            }
//        }

        return true;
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
        graph.addEdge("e3", "0", "2").setAttribute(GraphFormat.WEIGHT, 50);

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

        try (Scanner scanner = new Scanner(new File(getTestResourcePathMac()+name+".grph"))) {
            scanner.useDelimiter(GraphFormat.DELIMITER);
            if (scanner.hasNext()) scanner.next(); //ignore header

            List<String> lines = new ArrayList<>();
            while (scanner.hasNext()){
                lines.add(scanner.next());
            }

            if (lines.size() !=3){
                fail();
            }
            assertEquals("0:17-1:18 (e1)", lines.get(0));
            assertEquals("1:18-3:20 (e2)", lines.get(1));
            assertEquals("0:17-2:19 (e3)", lines.get(2));

        } catch (IOException e){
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

        try (Scanner scanner = new Scanner(new File(getTestResourcePathMac()+name+".grph"))) {
            scanner.useDelimiter(GraphFormat.DELIMITER);
            if (scanner.hasNext()) scanner.next(); //ignore header

            List<String> lines = new ArrayList<>();
            while (scanner.hasNext()){
                lines.add(scanner.next());
            }

            if (lines.size() !=3){
                fail();
            }
            assertEquals("0-1 (e1)", lines.get(0));
            assertEquals("1-3 (e2)", lines.get(1));
            assertEquals("0-2 (e3)", lines.get(2));

        } catch (IOException e){
            fail();
        }
    }

}
