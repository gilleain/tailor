package tailor.engine.rewrite;

import java.util.HashMap;
import java.util.Map;

/**
 * Applies a rule to a graph, using the double-pushout (DPO) approach:
 * the matched part of the pattern graph (L) that is not covered by the
 * interface graph (I) is deleted from the target graph to make the
 * context graph (C), and then the part of the replacement graph (R) that
 * is not covered by I is added to C to make the final graph (H).
 */
public class RuleApplicator {

	/**
	 * Apply the rule to the graph at this match.
	 *
	 * @param rule to apply
	 * @param match the context to apply the rule
	 * @param targetGraph the graph to apply the rule to
	 * @return the input graph transformed
	 */
	public Graph apply(Rule rule, Match match, Graph targetGraph) {

		// Determine obsolete parts of G, to make C
		Graph contextGraph = makeContext(targetGraph, match, rule.getPatternGraph(), rule.getInterfaceGraph());
		// TODO - split above into:
		// a) get obsolete parts
		// b) get old attributes from obsolete parts
		// c) rule.operate(oldAttr) -> newAttr
		// d) pass the newAttr to 'makeFinal' below

		// The interface graph's vertices, relocated into the context graph via the match.
		Match interfaceToContext = composeInterfaceToContext(rule.getInversePhiL(), match);

		// Determine fresh parts to add to C to make H
		return makeFinal(contextGraph, rule.getReplacementGraph(), rule.getPhiR(), interfaceToContext);
	}

	/**
	 * Make the context graph from the target graph, the match between the pattern (L-graph)
	 * and the target graph, and the interface graph (I-graph).
	 *
	 * @param targetGraph the graph that the rule is applied to
	 * @param match the match between the pattern graph of the rule, and the target graph
	 * @param patternGraph the l-graph of the rule
	 * @param interfaceGraph the interface graph of the rule
	 * @return the context graph
	 */
	private Graph makeContext(Graph targetGraph, Match match, Graph patternGraph, Graph interfaceGraph) {
		Graph contextGraph = new Graph(targetGraph);

		// TODO - handle merged or split vertices; this assumes the interface graph
		// shares the pattern graph's vertex indices one-for-one, so only edges that
		// are matched but not preserved by the interface need to be removed.

		for (int lVx = 0; lVx < patternGraph.size(); lVx++) {
			int gVx = match.get(lVx);	// matched x vertex in G
			for (int lVy = lVx + 1; lVy < patternGraph.size(); lVy++) {
				int gVy = match.get(lVy);	// matched y vertex in G
				boolean edgeInL = patternGraph.hasEdge(lVx, lVy);
				boolean edgeInI = interfaceGraph.hasEdge(lVx, lVy);
				if (edgeInL && !edgeInI && contextGraph.hasEdge(gVx, gVy)) {
					contextGraph.removeEdge(gVx, gVy);
				}
			}
		}
		return contextGraph;
	}

	/**
	 * Composes the I-&gt;L morphism with the match (L-&gt;G) to get the vertices of the
	 * interface graph relocated into the (target/context) graph.
	 */
	private Match composeInterfaceToContext(Match inversePhiL, Match match) {
		Map<Integer, Integer> mapping = new HashMap<>();
		for (Map.Entry<Integer, Integer> entry : inversePhiL.asMap().entrySet()) {
			int interfaceVertex = entry.getKey();
			int patternVertex = entry.getValue();
			mapping.put(interfaceVertex, match.get(patternVertex));
		}
		return new Match(mapping);
	}

	/**
	 * Make the final graph (H) by adding the fresh parts of the replacement graph (R) -
	 * the vertices and edges not already present via the interface graph - to the
	 * context graph (C).
	 *
	 * @param contextGraph the graph C, with the obsolete parts of the match removed
	 * @param replacementGraph the r-graph of the rule
	 * @param phiR the morphism from the interface graph to the replacement graph
	 * @param interfaceToContext the interface graph's vertices, relocated into contextGraph
	 * @return the final, rewritten graph
	 */
	private Graph makeFinal(Graph contextGraph, Graph replacementGraph, Match phiR, Match interfaceToContext) {
		Graph finalGraph = new Graph(contextGraph);

		// Map each replacement-graph vertex to its vertex in the final graph: vertices
		// in the image of phiR already exist (via the interface), fresh ones need adding.
		Map<Integer, Integer> replacementToFinal = new HashMap<>();
		for (Map.Entry<Integer, Integer> entry : phiR.asMap().entrySet()) {
			int interfaceVertex = entry.getKey();
			int replacementVertex = entry.getValue();
			replacementToFinal.put(replacementVertex, interfaceToContext.get(interfaceVertex));
		}
		for (int rVx = 0; rVx < replacementGraph.size(); rVx++) {
			if (!replacementToFinal.containsKey(rVx)) {
				int newVertex = finalGraph.addVertex(replacementGraph.vertexLabel(rVx));
				replacementToFinal.put(rVx, newVertex);
			}
		}

		for (int rVx = 0; rVx < replacementGraph.size(); rVx++) {
			int fVx = replacementToFinal.get(rVx);
			for (int rVy = rVx + 1; rVy < replacementGraph.size(); rVy++) {
				if (!replacementGraph.hasEdge(rVx, rVy)) {
					continue;
				}
				int fVy = replacementToFinal.get(rVy);
				if (!finalGraph.hasEdge(fVx, fVy)) {
					finalGraph.addEdge(fVx, fVy, replacementGraph.edgeLabel(rVx, rVy));
				}
			}
		}

		return finalGraph;
	}

}
