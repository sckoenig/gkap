package gkap.aufgabe01;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.DefaultGraph;
import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class GraphFormatTests {

    /**
     * Format richtig ohne optionale Daten
     * @author FG
     */
    @Test
    public void EinlesenTestRichtigOhneOptionen()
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

        Path resourceDirectory = Paths.get("src","test","TestResourcen");
        String absolutePath = resourceDirectory.toFile().getAbsolutePath();
        String testfilePfad =absolutePath+"\\testfile.grph" ;//EinlesenTests.class.getResource("testfile.grph").getPath();
        System.out.println(absolutePath);
        System.out.println(testfilePfad);

        Graph testGraph=null;
        try {
            testGraph = GraphFormat.readGraphFromFile(testfilePfad);
        }catch (FileNotFoundException fnfe){
            fail(fnfe.getMessage());
        }
        System.out.println(referenceGraph);
        System.out.println(testGraph);

        System.out.println(
            referenceGraph.getNodeSet().stream().map(x->x.toString()+" Attribute:"+x.getAttribute("attribute")).collect(Collectors.joining(" "))
        );
        System.out.println(
                testGraph.getNodeSet().stream().map(x->x.toString()+" Attribute:"+x.getAttribute("attribute")).collect(Collectors.joining(" "))
        );
        System.out.println(
                referenceGraph.getEdgeSet().stream().map(x->x.toString()+" Weight:"+x.getAttribute("weight")).collect(Collectors.joining(" "))
        );
        System.out.println(
                testGraph.getEdgeSet().stream().map(x->x.toString()+" Weight:"+x.getAttribute("weight")).collect(Collectors.joining(" "))
        );


        /*
            TODO: FG: 2023-11-01;
            Ich bekomme den test nicht zum laufen, weil der Vergleich der Graphen fehlschlägt.
            Die Graphen verglichen mit grph.equals(grph) schlägt fehl und == ebenso.
            Wenn man nach Graphentyp (DefaultGraph), ID, Nodes und Kanten geht, sind die graphen gleich

            2023-11-02: Habe jetzt eine eine eigene methode geschrieben, welche die graphen nach den genannten eigenschaften vergleich. Achtung: reihenfolge der Knoten und Kanten ist wichtig.
            die methode kann also nicht mit isomorphienen umgehen.
         */

        //assertEquals(referenceGraph,testGraph,"Graphen sind Ungleich!");
        //assertTrue(referenceGraph==testGraph,"Graphen sind Ungleich!");
        //assertSame(referenceGraph,testGraph);
        assertTrue(compareGraphs(referenceGraph,testGraph),"Graphen sind Ungleich!");


        //boolean comparer = compareGraphs(referenceGraph,testGraph);
        //System.out.println("die Graphen sind gleich: "+comparer);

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

}
