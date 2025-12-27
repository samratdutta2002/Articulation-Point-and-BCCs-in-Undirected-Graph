import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;

public class Graph<T> {

    private final Map<T, Set<T>> adjList;
    private final Set<Edge<T>> edges;

    public Graph() {
        adjList = new HashMap<>();
        edges = new HashSet<>();
    }

    public Graph(Graph<T> other) { // copy constructor

        this.adjList = new HashMap<>();
        this.edges = new HashSet<>();

        // Copy adjacency list
        for (Map.Entry<T, Set<T>> entry : other.adjList.entrySet()) {
            T u = entry.getKey();
            this.adjList.put(u, new HashSet<>(entry.getValue()));
        }
        // Copy edges
        for (Edge<T> e : other.edges) {
            this.edges.add(new Edge<>(e.u, e.v));
        }
    }


    private void addVertexIfAbsent(T v) {
        if (v == null)
            throw new IllegalArgumentException("Vertex cannot be null");
        adjList.putIfAbsent(v, new HashSet<>());
    }
    public boolean containsVertex(T v) {
        return adjList.containsKey(v);
    }



    /**
     * Adds an edge between u and v.
     * u source
     * v destination
     * undirected true → undirected, false → directed
     */
    public void addEdge(T u, T v, boolean undirected) {

        if (u == null || v == null)
            throw new IllegalArgumentException("Vertices cannot be null");

        addVertexIfAbsent(u);
        addVertexIfAbsent(v);

        // Add u -> v
        if (adjList.get(u).add(v)) {
            edges.add(new Edge<>(u, v));
        }

        // If undirected, add v -> u
        if (undirected) {
            if (adjList.get(v).add(u)) {
                edges.add(new Edge<>(v, u));
            }
        }
    }

    // getter methods
    public boolean containsEdge(T u, T v) {
        return adjList.containsKey(u) && adjList.get(u).contains(v);
    }
    public Set<Edge<T>> getEdges() {
        return Collections.unmodifiableSet(edges);
    }
    public Set<T> getVertices() {
        return Collections.unmodifiableSet(adjList.keySet());
    }
    public Set<T> getAdjVertices(T v) {
        return adjList.getOrDefault(v, Collections.emptySet());
    }    


    // Build graph from list of edges
    public void buildFromEdges(Collection<Edge<T>> edgeList, boolean undirected) {
        for (Edge<T> e : edgeList) {
            addEdge(e.u, e.v, undirected);
        }
    }


    public int vertexCount() {
        return adjList.size();
    }
    public int edgeCount() {
        return edges.size();
    }
    public String toString(){
        String str = "";
        for (T u : adjList.keySet()) {
            str += u + " -> ";
            for (T v : adjList.get(u)) 
                str += v + ", ";
            str += "\n";
        }
        return str;
    }
    public void printGraph() {
        for (T u : adjList.keySet()) {
            System.out.print(u + " -> ");
            for (T v : adjList.get(u)) {
                System.out.print(v + ", ");
            }
            System.out.println();
        }
    }
}

