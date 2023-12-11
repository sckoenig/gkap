package gkap.aufgabe03;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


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

    }

    /**
     * ÄK2.2: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseStartAndEndDifferent(){

    }

    /**
     * ÄK2.3: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseTourHasDuplicateEdges(){

    }

    /**
     * ÄK2.4: tour is not eulerian tour for graph -> false
     */
    @Test
    void isEulerianTourFalseEdgesNotSequential(){

    }

    /**
     * ÄK3.1: tour is eulerian tour for graph -> true
     */
    @Test
    void isEulerianTourTrueSingleGraph(){

    }

    /**
     * ÄK3.2: tour is eulerian tour for graph -> true
     */
    @Test
    void isEulerianTourTrueMultiGraph(){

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
