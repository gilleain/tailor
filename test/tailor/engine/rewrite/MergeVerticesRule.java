package tailor.engine.rewrite;

import java.util.Map;

/**
 * Example rule that matches two unconnected vertices (L) and merges them into
 * one, unioning their edges.
 */
public class MergeVerticesRule implements Rule {

	// match as sub-graph in the target: two vertices, no edge required between them
	private final Graph lGraph = makeLGraph();

	private Graph makeLGraph() {
		Graph graph = new Graph();
		graph.addVertices(2);
		return graph;
	}

	// a single, merged vertex
	private final Graph rGraph = makeRGraph();

	private Graph makeRGraph() {
		Graph graph = new Graph();
		graph.addVertex();
		return graph;
	}

	// both L vertices are preserved
	private final Graph iGraph = makeIGraph();

	private Graph makeIGraph() {
		Graph graph = new Graph();
		graph.addVertices(2);
		return graph;
	}

	private final Match inversePhiL = new Match(Map.of(0, 0, 1, 1));

	// both interface vertices map onto the same replacement vertex: a merge
	private final Match phiR = new Match(Map.of(0, 0, 1, 0));

	@Override
	public Attributes operate(Attributes oldAttributes) {
		return null;
	}

	@Override
	public Graph getPatternGraph() {
		return lGraph;
	}

	@Override
	public Graph getInterfaceGraph() {
		return iGraph;
	}

	@Override
	public Graph getReplacementGraph() {
		return rGraph;
	}

	@Override
	public Match getInversePhiL() {
		return inversePhiL;
	}

	@Override
	public Match getPhiR() {
		return phiR;
	}

}
