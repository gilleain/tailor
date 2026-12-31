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
	}

}
