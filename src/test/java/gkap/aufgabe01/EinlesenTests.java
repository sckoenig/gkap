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

public class EinlesenTests {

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
         */

        //assertEquals(referenceGraph,testGraph,"Graphen sind Ungleich!");
        //assertTrue(referenceGraph==testGraph,"Graphen sind Ungleich!");
        assertSame(referenceGraph,testGraph);
    }
}
