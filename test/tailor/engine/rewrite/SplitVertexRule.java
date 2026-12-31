package tailor.engine.rewrite;

import java.util.Map;

/**
 * Example rule that matches a single vertex (L) and splits it into two,
 * each a copy of the original (so neither leaves any preserved edge
 * dangling), connected to each other by a fresh edge.
 */
public class SplitVertexRule implements Rule {

	// match as sub-graph in the target: a single vertex
	private final Graph lGraph = makeLGraph();

	private Graph makeLGraph() {
		Graph graph = new Graph();
		graph.addVertex();
		return graph;
	}

	// two vertices, connected to each other
	private final Graph rGraph = makeRGraph();

	private Graph makeRGraph() {
		Graph graph = new Graph();
		graph.addVertices(2);
		graph.addEdge(0, 1);
		return graph;
	}

	// two interface vertices, both representing (preimages of) the single L vertex
	private final Graph iGraph = makeIGraph();

	private Graph makeIGraph() {
		Graph graph = new Graph();
		graph.addVertices(2);
		return graph;
	}

	// both interface vertices map onto the same pattern vertex: a split
	private final Match inversePhiL = new Match(Map.of(0, 0, 1, 0));

	private final Match phiR = new Match(Map.of(0, 0, 1, 1));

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
