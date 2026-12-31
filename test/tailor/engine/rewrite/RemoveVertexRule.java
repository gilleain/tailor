package tailor.engine.rewrite;

import java.util.Map;

/**
 * Example rule that matches an edge (L) and deletes one of its endpoints,
 * keeping only the other: a pure vertex (and incident edge) deletion.
 */
public class RemoveVertexRule implements Rule {

	// match as sub-graph in the target: an edge, vertex 1 of which is to be deleted
	private final Graph lGraph = makeLGraph();

	private Graph makeLGraph() {
		Graph graph = new Graph();
		graph.addVertices(2);
		graph.addEdge(0, 1);
		return graph;
	}

	// only vertex 0 survives
	private final Graph rGraph = makeRGraph();

	private Graph makeRGraph() {
		Graph graph = new Graph();
		graph.addVertex();
		return graph;
	}

	private final Graph iGraph = makeIGraph();

	private Graph makeIGraph() {
		Graph graph = new Graph();
		graph.addVertex();
		return graph;
	}

	// I has no preimage for L vertex 1, so it is deleted
	private final Match inversePhiL = new Match(Map.of(0, 0));

	private final Match phiR = new Match(Map.of(0, 0));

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
