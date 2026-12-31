package tailor.engine.rewrite;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class TestRuleApplicator {
	
	@Test
	public void testAddVertexRuleToSingleEdge() {
		// Given
		Rule addVertex = new AddVertexRule();
		Graph targetGraph = new Graph();
		targetGraph.addVertices(2);
		targetGraph.addEdge(0, 1);
		Match match = Match.create().map(0, 0).map(1, 1).toMatch();
		
		// When
		RuleApplicator ruleApplicator = new RuleApplicator();
		Graph appliedGraph = ruleApplicator.apply(addVertex, match, targetGraph);
		
		// Then
		assertEquals(3, appliedGraph.vertexCount());
		assertEquals(3, appliedGraph.edgeCount());
	}
	
	@Test
	public void testAddVertexRuleToSquare() {
		// Given
		Rule addVertex = new AddVertexRule();
		Graph targetGraph = new Graph();
		targetGraph.addVertices(4);
		targetGraph.addEdge(0, 1);
		targetGraph.addEdge(0, 3);
		targetGraph.addEdge(1, 2);
		targetGraph.addEdge(2, 3);
		Match match = Match.create().map(0, 1).map(1, 2).toMatch();
		
		// When
		RuleApplicator ruleApplicator = new RuleApplicator();
		Graph appliedGraph = ruleApplicator.apply(addVertex, match, targetGraph);
		
		// Then
		assertEquals(5, appliedGraph.vertexCount());
		assertEquals(6, appliedGraph.edgeCount());
	}

	@Test
	public void testRemoveVertexRuleDeletesUnpreservedVertex() {
		// Given
		Rule removeVertex = new RemoveVertexRule();
		Graph targetGraph = new Graph();
		targetGraph.addVertices(2);
		targetGraph.addEdge(0, 1);
		Match match = Match.create().map(0, 0).map(1, 1).toMatch();

		// When
		RuleApplicator ruleApplicator = new RuleApplicator();
		Graph appliedGraph = ruleApplicator.apply(removeVertex, match, targetGraph);

		// Then
		assertEquals(1, appliedGraph.vertexCount());
		assertEquals(0, appliedGraph.edgeCount());
	}

	@Test
	public void testRemoveVertexRuleReindexesSurvivingVertices() {
		// Given: a triangle, deleting the matched vertex 1 should leave vertices
		// 0 and 2 behind, reindexed to 0 and 1, still joined by their edge.
		Rule removeVertex = new RemoveVertexRule();
		Graph targetGraph = new Graph();
		targetGraph.addVertices(3);
		targetGraph.addEdge(0, 1);
		targetGraph.addEdge(1, 2);
		targetGraph.addEdge(0, 2);
		Match match = Match.create().map(0, 0).map(1, 1).toMatch();

		// When
		RuleApplicator ruleApplicator = new RuleApplicator();
		Graph appliedGraph = ruleApplicator.apply(removeVertex, match, targetGraph);

		// Then
		assertEquals(2, appliedGraph.vertexCount());
		assertEquals(1, appliedGraph.edgeCount());
	}

	@Test
	public void testMergeVerticesRuleUnionsEdgesOntoSurvivor() {
		// Given: vertices 0 and 1 are merged; each has its own external neighbor,
		// so the merged vertex should end up connected to both.
		Rule mergeVertices = new MergeVerticesRule();
		Graph targetGraph = new Graph();
		targetGraph.addVertices(4);
		targetGraph.addEdge(0, 2);
		targetGraph.addEdge(1, 3);
		Match match = Match.create().map(0, 0).map(1, 1).toMatch();

		// When
		RuleApplicator ruleApplicator = new RuleApplicator();
		Graph appliedGraph = ruleApplicator.apply(mergeVertices, match, targetGraph);

		// Then
		assertEquals(3, appliedGraph.vertexCount());
		assertEquals(2, appliedGraph.edgeCount());
	}

	@Test
	public void testSplitVertexRuleClonesPreservedEdges() {
		// Given: vertex 0 is split into two copies; both should keep the original's
		// edges to vertices 1 and 2, plus a fresh edge joining the two copies.
		Rule splitVertex = new SplitVertexRule();
		Graph targetGraph = new Graph();
		targetGraph.addVertices(3);
		targetGraph.addEdge(0, 1);
		targetGraph.addEdge(0, 2);
		Match match = Match.create().map(0, 0).toMatch();

		// When
		RuleApplicator ruleApplicator = new RuleApplicator();
		Graph appliedGraph = ruleApplicator.apply(splitVertex, match, targetGraph);

		// Then
		assertEquals(4, appliedGraph.vertexCount());
		assertEquals(5, appliedGraph.edgeCount());
	}

}
