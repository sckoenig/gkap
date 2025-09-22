## GKAP

## About
Team project for the practical part of the GKA (Graphentheoretische Konzepte und Algorithmen) course.
Implements several Graph Utilities and Algorithms using the [GraphStream](https://graphstream-project.org/)
library.

## Contents

This project contains:
- A simple CLI to visualize Graphs and interacting with Algorithms
- Implementations and JUnit Tests for Graph Algorithms (Dijkstra, Kruskal, Hierholzer) and Utilities
- A simple Runtime and Energy Measuring Test for the Hierholzer Algorithm on different graph sizes

## Usage


To build the Graph Vizualizer CLI, use:
```shell
mvn clean package -DskipTests 
java -jar ./target/GraphViz.jar
```

To build the Euler Hierholzer measurement, use:
```shell
mvn clean package -DskipTests -PmeasuringEuler
```
To measure Energy, the ``benchmark.sh`` script can be used. Please note, that 
you will need [joularjx](https://github.com/joular/joularjx).