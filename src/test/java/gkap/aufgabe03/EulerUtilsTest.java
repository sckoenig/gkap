package gkap.aufgabe03;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EulerUtilsTest {

    /*
     * 2: generateEulerianGraph
     * ÄK1: nodes < 1       -> Exception
     * ÄK2: edges < nodes   -> Exception
     * ÄK3: name == null    -> Exception
     * ÄK4: valid input     -> eulerian graph
     */


    private Graph singleEulerGraph;
    private Graph multiEulerGraph;

    /*
     * 3: isEulerianTour
     * ÄK1: input null      -> Exception
     * ÄK2: tour is not eulerian tour for graph -> false
     * ÄK3: tour is eulerian tour for graph     -> true
     */

    /**
     * ÄK2.1: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseTourSizeTooSmall(){
        int[] notEulerian = new int[]{1, 2, 3, 4, 5};
        assertFalse(EulerUtils.isEulerianTour(singleEulerGraph, arrayToEdgeList(singleEulerGraph, notEulerian)));
    }

    /**
     * ÄK2.2: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseStartAndEndDifferent(){
        int[] notEulerian = new int[]{1, 7, 9, 8, 2, 3, 4, 6, 5};
        assertFalse(EulerUtils.isEulerianTour(singleEulerGraph, arrayToEdgeList(singleEulerGraph, notEulerian)));
    }

    /**
     * ÄK2.3: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseTourHasDuplicateEdges(){
        int[] notEulerian = new int[]{1, 7, 9, 8, 2, 2, 3, 4, 5};
        assertFalse(EulerUtils.isEulerianTour(singleEulerGraph, arrayToEdgeList(singleEulerGraph, notEulerian)));
    }

    /**
     * ÄK2.4: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseEdgesNotSequential(){
        int[] notEulerian1 = new int[]{7, 5, 4, 2, 3, 9, 6, 1, 8};
        int[] notEulerian2 = new int[]{6, 7, 9, 8, 5, 4, 3, 2, 1};
        //assertFalse(EulerUtils.isEulerianTour(singleEulerGraph, arrayToEdgeList(singleEulerGraph, notEulerian1)));
        assertFalse(EulerUtils.isEulerianTour(singleEulerGraph, arrayToEdgeList(singleEulerGraph, notEulerian2)));
    }

    /**
     * ÄK2.5: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseWrongEdges(){
        int[] wrongTour = new int[]{1, 8, 9, 7, 2, 3, 4, 5, 6};
        assertFalse(EulerUtils.isEulerianTour(singleEulerGraph, arrayToEdgeList(multiEulerGraph, wrongTour)));
    }

    /**
     * ÄK3.1: tour is eulerian tour for graph -> true
     */
    @Test
    void isEulerianTourTrueSingleGraph(){
        int[] euler1 = new int[]{1, 8, 9, 7, 2, 3, 4, 5, 6};
        int[] euler2 = new int[]{8, 7, 9, 3, 2, 1, 6, 5, 4};
        int[] euler3 = new int[]{2, 3, 4, 5, 6, 1, 8, 9, 7};
        List<Edge> eulerTour1 = arrayToEdgeList(singleEulerGraph, euler1);
        List<Edge> eulerTour2 = arrayToEdgeList(singleEulerGraph, euler2);
        List<Edge> eulerTour3 = arrayToEdgeList(singleEulerGraph, euler3);
        List<Edge> eulerTour4 = new ArrayList<>(eulerTour1);
        Collections.reverse(eulerTour4);

        assertTrue(EulerUtils.isEulerianTour(this.singleEulerGraph, eulerTour1));
        assertTrue(EulerUtils.isEulerianTour(this.singleEulerGraph, eulerTour2));
        assertTrue(EulerUtils.isEulerianTour(this.singleEulerGraph, eulerTour3));
        assertTrue(EulerUtils.isEulerianTour(this.singleEulerGraph, eulerTour4));
    }

    /**
     * ÄK3.2: tour is eulerian tour for graph -> true
     */
    @Test
    void isEulerianTourTrueMultiGraph(){
        int[] euler1 = new int[]{12, 1, 15, 6, 7, 8, 9, 5, 4, 13, 3, 2, 14, 10, 11, 16};
        int[] euler3 = new int[]{7, 14, 5, 4, 8, 10, 9, 13, 3, 2, 15, 12, 1, 11, 16, 6};
        List<Edge> eulerTour1 = arrayToEdgeList(multiEulerGraph, euler1);
        List<Edge> eulerTour2 = new ArrayList<>(eulerTour1);
        Collections.reverse(eulerTour2);
        List<Edge> eulerTour3 = arrayToEdgeList(multiEulerGraph, euler3);
        List<Edge> eulerTour4 = new ArrayList<>(eulerTour3);
        Collections.reverse(eulerTour4);

        assertTrue(EulerUtils.isEulerianTour(this.multiEulerGraph, eulerTour1));
        assertTrue(EulerUtils.isEulerianTour(this.multiEulerGraph, eulerTour2));
        assertTrue(EulerUtils.isEulerianTour(this.multiEulerGraph, eulerTour3));
        assertTrue(EulerUtils.isEulerianTour(this.multiEulerGraph, eulerTour4));
    }

    private List<Edge> arrayToEdgeList(Graph graph, int[] array){
        return Arrays.stream(array).mapToObj(i -> (Edge) graph.getEdge(String.valueOf(i))).toList();
    }

    @BeforeEach
    void setup(){
        this.singleEulerGraph = getSingleGraph();
        this.multiEulerGraph = getSingleGraph();
        this.multiEulerGraph.addEdge("10", "2", "6");
        this.multiEulerGraph.addEdge("11", "2", "3");
        this.multiEulerGraph.addEdge("12", "1", "1");
        this.multiEulerGraph.addEdge("13", "4", "4");
        this.multiEulerGraph.addEdge("14", "2", "6");
        this.multiEulerGraph.addEdge("15", "1", "2");
        this.multiEulerGraph.addEdge("16", "1", "3");
    }

    private Graph getSingleGraph(){
        Graph g = new MultiGraph("euler");
        g.setStrict(false);
        g.setAutoCreate(true);
        g.addEdge("1", "1", "2");
        g.addEdge("2", "2", "3");
        g.addEdge("3", "3", "4");
        g.addEdge("4", "4", "5");
        g.addEdge("5", "5", "6");
        g.addEdge("6", "6", "1");
        g.addEdge("7", "2", "6");
        g.addEdge("8", "2", "4");
        g.addEdge("9", "4", "6");

        return g;
    }

}
