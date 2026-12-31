package tailor.engine.rewrite;

/**
 * Applies a rule to a graph.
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
		// d) pass the newAttr to 'makeH' below
		

		// Determine fresh parts to add to C to make H
		return makeFinal(contextGraph);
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
		
		// TODO - use inversePhiL to bridge the match (?)
		
		// TODO - handle merged or split vertices
		
		for (int lVx = 0; lVx < patternGraph.size(); lVx++) {
			int gVx = match.get(lVx);	// matched x vertex in G
			for (int lVy = lVx + 1; lVy < patternGraph.size(); lVy++) {	
				int gVy = match.get(lVy);	// matched y vertex in G
				boolean edgeInG = targetGraph.hasEdge(gVx, gVy);
				boolean edgeInI = interfaceGraph.hasEdge(gVx, gVy);
				if (edgeInG && !edgeInI) {
					// delete edge in G
				} else {
					// ??
				}
			}
			
		}
		return contextGraph;
	}
	
	private Graph makeFinal(Graph cGraph) {
		// Use phiR to bridge cGraph to rGraph
		
		// TODO Auto-generated method stub
		return null;
	}

}
