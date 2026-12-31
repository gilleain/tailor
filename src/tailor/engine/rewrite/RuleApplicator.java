package tailor.engine.rewrite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Applies a rule to a graph, using the double-pushout (DPO) approach:
 * the matched part of the pattern graph (L) that is not covered by the
 * interface graph (I) is deleted from the target graph to make the
 * context graph (C), and then the part of the replacement graph (R) that
 * is not covered by I is added to C to make the final graph (H).
 *
 * The interface morphisms (inversePhiL: I -&gt; L, phiR: I -&gt; R) need not be
 * injective: a pattern vertex with no interface preimage is deleted, one with
 * several interface preimages is split into that many copies in the final
 * graph, and several interface vertices sharing a replacement vertex are
 * merged into one.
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
		ContextResult contextResult = makeContext(
				targetGraph, match, rule.getPatternGraph(), rule.getInterfaceGraph(), rule.getInversePhiL());
		// TODO - split above into:
		// a) get obsolete parts
		// b) get old attributes from obsolete parts
		// c) rule.operate(oldAttr) -> newAttr
		// d) pass the newAttr to 'makeFinal' below

		// The interface graph's vertices, relocated into the context graph via the match.
		Match interfaceToContext = composeInterfaceToContext(
				rule.getInversePhiL(), match, contextResult.targetToContext());

		// Determine fresh parts to add to C to make H
		return makeFinal(contextResult.graph(), rule.getReplacementGraph(), rule.getPhiR(), interfaceToContext);
	}

	/**
	 * The context graph (C), plus where every target-graph vertex ended up in it
	 * (absent if the vertex was deleted).
	 */
	private record ContextResult(Graph graph, Map<Integer, Integer> targetToContext) {}

	/**
	 * Make the context graph from the target graph, the match between the pattern (L-graph)
	 * and the target graph, and the interface graph (I-graph).
	 *
	 * @param targetGraph the graph that the rule is applied to
	 * @param match the match between the pattern graph of the rule, and the target graph
	 * @param patternGraph the l-graph of the rule
	 * @param interfaceGraph the interface graph of the rule
	 * @param inversePhiL the morphism from the interface graph to the pattern graph
	 * @return the context graph, and where each target-graph vertex ended up in it
	 */
	private ContextResult makeContext(
			Graph targetGraph, Match match, Graph patternGraph, Graph interfaceGraph, Match inversePhiL) {
		Graph contextGraph = new Graph(targetGraph);

		Map<Integer, Integer> targetToContext = new HashMap<>();
		for (int vertex = 0; vertex < targetGraph.size(); vertex++) {
			targetToContext.put(vertex, vertex);
		}

		// A pattern vertex with no interface preimage at all is deleted; one with one
		// or more is preserved (more than one means it is split - handled in makeFinal).
		Set<Integer> preservedPatternVertices = new HashSet<>(inversePhiL.asMap().values());

		// Remove edges matched by the pattern but not preserved by the interface, for
		// pairs of pattern vertices that are both preserved - an edge incident to a
		// deleted vertex disappears automatically when that vertex is removed below.
		for (int lVx = 0; lVx < patternGraph.size(); lVx++) {
			if (!preservedPatternVertices.contains(lVx)) {
				continue;
			}
			int gVx = match.get(lVx);
			for (int lVy = lVx + 1; lVy < patternGraph.size(); lVy++) {
				if (!preservedPatternVertices.contains(lVy)) {
					continue;
				}
				int gVy = match.get(lVy);
				boolean edgeInL = patternGraph.hasEdge(lVx, lVy);
				boolean edgeInI = hasInterfaceEdge(interfaceGraph, inversePhiL, lVx, lVy);
				if (edgeInL && !edgeInI && contextGraph.hasEdge(gVx, gVy)) {
					contextGraph.removeEdge(gVx, gVy);
				}
			}
		}

		// Delete matched vertices that the interface does not preserve, largest
		// target-graph index first so that earlier removals don't shift the index of
		// a vertex that is still waiting to be deleted.
		List<Integer> toDelete = new ArrayList<>();
		for (int lVx = 0; lVx < patternGraph.size(); lVx++) {
			if (!preservedPatternVertices.contains(lVx)) {
				toDelete.add(match.get(lVx));
			}
		}
		toDelete.sort(Collections.reverseOrder());
		for (int gVx : toDelete) {
			contextGraph.removeVertex(gVx);
			for (Map.Entry<Integer, Integer> entry : targetToContext.entrySet()) {
				Integer position = entry.getValue();
				if (position == null) {
					continue;
				} else if (position == gVx) {
					entry.setValue(null);
				} else if (position > gVx) {
					entry.setValue(position - 1);
				}
			}
		}

		return new ContextResult(contextGraph, targetToContext);
	}

	/**
	 * @return true if any interface-graph preimage of lVx is adjacent, in the interface
	 *         graph, to any interface-graph preimage of lVy.
	 */
	private boolean hasInterfaceEdge(Graph interfaceGraph, Match inversePhiL, int lVx, int lVy) {
		for (Map.Entry<Integer, Integer> entryX : inversePhiL.asMap().entrySet()) {
			if (entryX.getValue() != lVx) {
				continue;
			}
			for (Map.Entry<Integer, Integer> entryY : inversePhiL.asMap().entrySet()) {
				if (entryY.getValue() != lVy) {
					continue;
				}
				if (interfaceGraph.hasEdge(entryX.getKey(), entryY.getKey())) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Composes the I-&gt;L morphism, the match (L-&gt;G) and the target-to-context
	 * vertex mapping to get the vertices of the interface graph relocated into the
	 * context graph.
	 */
	private Match composeInterfaceToContext(Match inversePhiL, Match match, Map<Integer, Integer> targetToContext) {
		Map<Integer, Integer> mapping = new HashMap<>();
		for (Map.Entry<Integer, Integer> entry : inversePhiL.asMap().entrySet()) {
			int interfaceVertex = entry.getKey();
			int patternVertex = entry.getValue();
			int targetVertex = match.get(patternVertex);
			Integer contextVertex = targetToContext.get(targetVertex);
			if (contextVertex == null) {
				throw new IllegalStateException(
						"Interface vertex " + interfaceVertex + " is preserved, but its matched vertex was deleted");
			}
			mapping.put(interfaceVertex, contextVertex);
		}
		return new Match(mapping);
	}

	/**
	 * Make the final graph (H) by adding the fresh parts of the replacement graph (R) -
	 * the vertices and edges not already present via the interface graph - to the
	 * context graph (C), merging or splitting preserved vertices as phiR and
	 * inversePhiL demand.
	 *
	 * @param contextGraph the graph C, with the obsolete parts of the match removed
	 * @param replacementGraph the r-graph of the rule
	 * @param phiR the morphism from the interface graph to the replacement graph
	 * @param interfaceToContext the interface graph's vertices, relocated into contextGraph
	 * @return the final, rewritten graph
	 */
	private Graph makeFinal(Graph contextGraph, Graph replacementGraph, Match phiR, Match interfaceToContext) {
		Graph finalGraph = new Graph(contextGraph);

		// Tracks where each (originally-indexed) context-graph vertex currently sits
		// in finalGraph, as merges below remove vertices and shift later indices.
		Map<Integer, Integer> contextToFinal = new HashMap<>();
		for (int vertex = 0; vertex < contextGraph.size(); vertex++) {
			contextToFinal.put(vertex, vertex);
		}

		// Group by replacement vertex (several context vertices sharing one means a
		// MERGE) and by context vertex (one context vertex feeding several replacement
		// vertices means a SPLIT).
		Map<Integer, List<Integer>> replacementToContextVertices = new LinkedHashMap<>();
		Map<Integer, List<Integer>> contextVertexToReplacements = new LinkedHashMap<>();
		for (Map.Entry<Integer, Integer> entry : phiR.asMap().entrySet()) {
			int interfaceVertex = entry.getKey();
			int replacementVertex = entry.getValue();
			int contextVertex = interfaceToContext.get(interfaceVertex);
			replacementToContextVertices.computeIfAbsent(replacementVertex, key -> new ArrayList<>()).add(contextVertex);
			contextVertexToReplacements.computeIfAbsent(contextVertex, key -> new ArrayList<>()).add(replacementVertex);
		}

		// Merge: collapse every group of preserved context vertices that share a
		// replacement vertex down to one, unioning their edges.
		Map<Integer, Integer> replacementToFinal = new HashMap<>();
		for (Map.Entry<Integer, List<Integer>> entry : replacementToContextVertices.entrySet()) {
			int replacementVertex = entry.getKey();
			int survivorContextVertex = mergeContextVertices(finalGraph, contextToFinal, entry.getValue());
			replacementToFinal.put(replacementVertex, contextToFinal.get(survivorContextVertex));
		}

		// Split: for a context vertex feeding more than one replacement vertex, keep
		// the first replacement vertex on the original, and clone the vertex (copying
		// its preserved edges, so none are left dangling) for every other one.
		for (Map.Entry<Integer, List<Integer>> entry : contextVertexToReplacements.entrySet()) {
			List<Integer> replacementVertices = entry.getValue();
			if (replacementVertices.size() <= 1) {
				continue;
			}
			int originalPosition = contextToFinal.get(entry.getKey());
			replacementToFinal.put(replacementVertices.get(0), originalPosition);
			for (int index = 1; index < replacementVertices.size(); index++) {
				int clonePosition = cloneVertex(finalGraph, originalPosition);
				replacementToFinal.put(replacementVertices.get(index), clonePosition);
			}
		}

		// Map each remaining (fresh) replacement-graph vertex, not in the image of
		// phiR, to a newly added vertex in the final graph.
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
				if (fVx != fVy && !finalGraph.hasEdge(fVx, fVy)) {
					finalGraph.addEdge(fVx, fVy, replacementGraph.edgeLabel(rVx, rVy));
				}
			}
		}

		return finalGraph;
	}

	/**
	 * Merges a group of (originally-indexed) context vertices - resolved to their
	 * current position via contextToFinal - into one surviving vertex in graph,
	 * unioning their edges, and updates contextToFinal to reflect the merge and any
	 * index shift it causes.
	 *
	 * @return one of the original context-vertex ids from the group, usable to look
	 *         up the survivor's current position via contextToFinal
	 */
	private int mergeContextVertices(Graph graph, Map<Integer, Integer> contextToFinal, List<Integer> contextVertices) {
		Set<Integer> currentPositions = new LinkedHashSet<>();
		for (int contextVertex : contextVertices) {
			currentPositions.add(contextToFinal.get(contextVertex));
		}
		List<Integer> sorted = new ArrayList<>(currentPositions);
		Collections.sort(sorted);

		int survivor = sorted.get(0);
		for (int index = sorted.size() - 1; index >= 1; index--) {
			int other = sorted.get(index);
			for (int neighbor : new ArrayList<>(graph.neighbors(other))) {
				if (neighbor == survivor || graph.hasEdge(survivor, neighbor)) {
					continue;
				}
				graph.addEdge(survivor, neighbor, graph.edgeLabel(other, neighbor));
			}
			graph.removeVertex(other);
			for (Map.Entry<Integer, Integer> entry : contextToFinal.entrySet()) {
				int position = entry.getValue();
				if (position == other) {
					entry.setValue(survivor);
				} else if (position > other) {
					entry.setValue(position - 1);
				}
			}
		}
		return contextVertices.get(0);
	}

	/**
	 * Adds a copy of originalPosition to graph, with the same label and edges, so
	 * that splitting a vertex does not leave any of its preserved edges dangling.
	 *
	 * @return the new vertex's index
	 */
	private int cloneVertex(Graph graph, int originalPosition) {
		int clone = graph.addVertex(graph.vertexLabel(originalPosition));
		for (int neighbor : new ArrayList<>(graph.neighbors(originalPosition))) {
			graph.addEdge(clone, neighbor, graph.edgeLabel(originalPosition, neighbor));
		}
		return clone;
	}

}
