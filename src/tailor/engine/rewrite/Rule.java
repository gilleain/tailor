package tailor.engine.rewrite;

/**
 * Rewrite rule for graphs.
 */
public interface Rule {
	
	/**
	 * Convert the attributes of a match into new attributes to 
	 * set in the fresh parts of the new graph, transforming them 
	 * along the way.
	 * 
	 * @param oldAttributes attributes of the graph we are matching against
	 * @return the transformed attributes
	 */
	public Attributes operate(Attributes oldAttributes);

	/**
	 * @return the pattern graph (L) that this rule looks for in the target graph.
	 */
	public Graph getPatternGraph();

	/**
	 * @return the interface graph (I), the part of the pattern that is preserved
	 *         (rather than deleted) when the rule is applied.
	 */
	public Graph getInterfaceGraph();

	/**
	 * @return the replacement graph (R) that is spliced into the target graph
	 *         in place of the matched pattern.
	 */
	public Graph getReplacementGraph();

	/**
	 * @return the morphism from the interface graph (I) to the pattern graph (L),
	 *         identifying which pattern vertices survive the rewrite.
	 */
	public Match getInversePhiL();

	/**
	 * @return the morphism from the interface graph (I) to the replacement graph (R),
	 *         identifying where the surviving vertices end up.
	 */
	public Match getPhiR();
}
