package gkap.aufgabe03;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Node;

import java.util.List;

/**
 * Contains the starting Node and list of edges for a tour. The edges are visited in sequential order.
 * Starting node is stored to find the correct node visiting order for GraphStreams undirected edges.
 *
 * @param startingNode first Node of tour
 * @param edges        sequential List of visited edges
 */
public record Tour(Node startingNode, List<Edge> edges) {
}
