package gkap.aufgabe03;

import org.graphstream.graph.Graph;

public class Main {


    public static void main(String[] args) {

        int step = 10000;
        long startTime;
        long endTime;

        for (int i = 1; i < 10; i++) {
            Graph g = EulerUtils.generateEulerianGraph("g", i * step, i * step * 20);


            startTime = System.currentTimeMillis();
            Tour t2 = new HierholzerClone(g).getEulerianTour();
            endTime = System.currentTimeMillis();

            System.out.println("mit Clone: " + (endTime - startTime));

            startTime = System.currentTimeMillis();
            Tour t = new Hierholzer(g).getEulerianTour();
            endTime = System.currentTimeMillis();

            System.out.println("ohne Clone: " + (endTime - startTime));

        }

    }

}
