package tailor.engine.rewrite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

/**
 * A simple labelled, undirected graph - used both as the pattern held by a
 * {@link Rule} and as the target graph that a {@link Rewriter} transforms.
 *
 * Vertices are identified by their index (0-based, in the order they were
 * added). Vertex and edge labels are compared by {@link VF2Matcher} to
 * decide whether a pattern vertex/edge is compatible with a target
 * vertex/edge - a label of <code>null</code> acts as a wildcard, matching
 * anything.
 */
public class Graph {

	private final List<String> vertexLabels = new ArrayList<>();
	private final List<Set<Integer>> adjacency = new ArrayList<>();
	private final Map<String, String> edgeLabels = new HashMap<>();

	public Graph() {
		
	}
	
	public Graph(Graph targetGraph) {
		for (String vertexLabel : targetGraph.vertexLabels) {
			vertexLabels.add(vertexLabel);
		}
		for (Set<Integer> adj : targetGraph.adjacency) {
			adjacency.add(new HashSet<Integer>(adj));
		}
		for (Entry<String, String> entry : targetGraph.edgeLabels.entrySet()) {
			edgeLabels.put(entry.getKey(), entry.getValue());
		}
	}

	public int size() {
		return vertexLabels.size();
	}
	
	public int addVertex(String label) {
		int index = vertexLabels.size();
		vertexLabels.add(label);
		adjacency.add(new LinkedHashSet<>());
		return index;
	}

	public int addVertex() {
		return addVertex(null);
	}
	
	public void addVertices(int count) {
		for (int index = 0; index < count; index++) {
			addVertex(null);
		}
	}

	public void addEdge(int a, int b) {
		addEdge(a, b, null);
	}

	public void addEdge(int a, int b, String label) {
		checkVertex(a);
		checkVertex(b);
		adjacency.get(a).add(b);
		adjacency.get(b).add(a);
		edgeLabels.put(edgeKey(a, b), label);
	}

	public int vertexCount() {
		return vertexLabels.size();
	}

	public String vertexLabel(int vertex) {
		checkVertex(vertex);
		return vertexLabels.get(vertex);
	}

	public Set<Integer> neighbors(int vertex) {
		checkVertex(vertex);
		return Collections.unmodifiableSet(adjacency.get(vertex));
	}

	public boolean hasEdge(int a, int b) {
		checkVertex(a);
		checkVertex(b);
		return adjacency.get(a).contains(b);
	}

	public void removeEdge(int a, int b) {
		checkVertex(a);
		checkVertex(b);
		adjacency.get(a).remove(b);
		adjacency.get(b).remove(a);
		edgeLabels.remove(edgeKey(a, b));
	}

	/**
	 * Removes a vertex and its incident edges, re-indexing every vertex after it
	 * down by one so that vertex indices stay dense (0-based, contiguous).
	 *
	 * @param vertex the vertex to remove
	 */
	public void removeVertex(int vertex) {
		checkVertex(vertex);
		for (int neighbor : new ArrayList<>(adjacency.get(vertex))) {
			removeEdge(vertex, neighbor);
		}
		vertexLabels.remove(vertex);
		adjacency.remove(vertex);
		for (Set<Integer> adj : adjacency) {
			Set<Integer> shifted = new LinkedHashSet<>();
			for (int neighbor : adj) {
				shifted.add(neighbor > vertex ? neighbor - 1 : neighbor);
			}
			adj.clear();
			adj.addAll(shifted);
		}
		Map<String, String> shiftedLabels = new HashMap<>();
		for (Entry<String, String> entry : edgeLabels.entrySet()) {
			String[] parts = entry.getKey().split(":");
			int a = Integer.parseInt(parts[0]);
			int b = Integer.parseInt(parts[1]);
			int shiftedA = a > vertex ? a - 1 : a;
			int shiftedB = b > vertex ? b - 1 : b;
			shiftedLabels.put(edgeKey(shiftedA, shiftedB), entry.getValue());
		}
		edgeLabels.clear();
		edgeLabels.putAll(shiftedLabels);
	}

	public String edgeLabel(int a, int b) {
		return edgeLabels.get(edgeKey(a, b));
	}

	public int degree(int vertex) {
		checkVertex(vertex);
		return adjacency.get(vertex).size();
	}

	private void checkVertex(int vertex) {
		if (vertex < 0 || vertex >= vertexLabels.size()) {
			throw new IndexOutOfBoundsException("No such vertex : " + vertex);
		}
	}

	private static String edgeKey(int a, int b) {
		return a < b ? (a + ":" + b) : (b + ":" + a);
	}

	public int edgeCount() {
		return edgeLabels.size();
	}
}
