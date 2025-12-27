import java.util.*;

public class BiConnected {

    private static final int unvisited = 0;
    private static final int visited = 1;
    private static final int processed = 2;
    private static long timer, dfsSubtree;

    private long totalComponents;

    private Graph<Vertex> graph;
    private Map<Vertex, Integer> status;
    private Map<Vertex, Long> dfsNo;
    private Map<Vertex, Long> lowPt;
    private Map<Vertex, Vertex> parent;
    private Set<Vertex> articulationPoints;
    private Deque<Edge<Vertex>> edgeStack = new ArrayDeque<>();
    private List<Graph<Vertex>> bcc;

    public BiConnected(Graph graph){
        this.graph = new Graph<>(graph);

        status = new HashMap<>();
        dfsNo = new HashMap<>();
        lowPt = new HashMap<>();
        parent = new HashMap<>();

        articulationPoints = new HashSet<>();
        bcc = new ArrayList<>();
    }

    public Set<Vertex> getArticulationPoints(){
        return articulationPoints;
    }
    public Map<Vertex, Long> getDfsNo(){
        return dfsNo;
    }
    public Map<Vertex, Long> getLowPt(){
        return lowPt;
    }

    public long articulationCount(){
        return articulationPoints.size();
    }
    public long bccCount(){
        return bcc.size();
    }
    public long componentCount(){
        return totalComponents;
    }



    public void performDFS(Vertex u){

        // 1. Marks u as visited
        status.put(u, visited);
        dfsNo.put(u, timer); // mark the DFS number of this vertex
        lowPt.put(u, timer); // initialise lowPt with dfsNo
        timer++;

        // 2. For every adjacent of 'u' that are unvisited and unprocessed, perform DFS
        for(Vertex v : graph.getAdjVertices(u)){

            if(status.get(v) == unvisited){

                parent.put(v, u); // set u as parent of v

                edgeStack.push(new Edge(u, v)); // push Edge u--v into the stack

                performDFS(v); // recursive DFS call

                lowPt.put(u, (Math.min( lowPt.get(u) , lowPt.get(v) ) ) ); // lowPt[u] = min(lowPt[u], lowPt[v])

                if( parent.get(u) == null ){ // vertex 'u' completed DFS and 'u' is root
                    dfsSubtree++; // one more subtree under this root
                    continue; // articulation test for ROOT happend in the end so continue
                }

                if( dfsNo.get(u) <= lowPt.get(v) ){
                    articulationPoints.add(u);
                    buildBCCGraph(u, v);
                }
                
            }

        }

        if(parent.get(u) != null){ // skip if 'u' is the root of DFS Traversal
            long min = lowPt.get(u);
            for(Vertex v : graph.getAdjVertices(u))
                if( ! parent.get(u).equals(v) ) // donot consider parent vertex of 'u' 
                    min = Math.min( ((status.get(v) == processed)? lowPt.get(v) : dfsNo.get(v)) , min);
            lowPt.put(u, min);
        }
        
        status.put(u, processed);
    }

    public List<Graph<Vertex>> computeBCC(boolean debug){

        if(graph == null)
            return bcc;

        timer = 1;
        totalComponents = 0;
        edgeStack.clear();

        for(Vertex v: graph.getVertices()){
            status.put(v, 0); // vertex v is marked unvisited
            dfsNo.put(v, 0L);
            lowPt.put(v, 0L);
            parent.put(v, null);
        }

        for(Vertex u: graph.getVertices()){

            if(status.get(u) == unvisited){
                dfsSubtree = 0;
                performDFS(u);
                totalComponents++;

                System.out.println("DFS ROOT = " + u + " has " + dfsSubtree + " connected components");

                if( dfsSubtree >= 2 ){
                    articulationPoints.add(u);
                    buildBCCGraph(u, null); // extract all edges left in the stack
                }

            }

            buildBCCGraph(u, null); // extract all edges left in the stack
        }

        if(debug){
            System.out.println("\nDFS Results:-");
            System.out.println("Total components: " + totalComponents);
            System.out.println("\nDFS Parent List: " + parent);
            System.out.println("\nDFS Number: " + dfsNo);
            System.out.println("\nLOW PT Number: " + lowPt);
        }

        return bcc;

    }

    public void buildBCCGraph(Vertex u, Vertex v) {

        if(edgeStack == null || edgeStack.size() == 0)
            return;

        Graph<Vertex> subBCC = new Graph<>();
        Edge<Vertex> e;

        // 1. Pop edges from stack and build initial BCC
        do {
            e = edgeStack.pop();
            Vertex v1 = e.u;
            Vertex v2 = e.v;
            subBCC.addEdge(v1, v2, true);
        } while (edgeStack.size() > 0 && !e.u.equals(u) && !e.v.equals(v));

        // 2. Collect vertices in this BCC
        Set<Vertex> bccVertices = new HashSet<>(subBCC.getVertices());

        // 3. Add missing edges among these vertices from original graph
        for (Vertex v1 : bccVertices) {
            for (Vertex v2 : graph.getAdjVertices(v1)) {
                // Add edge only if both endpoints are already in this BCC
                if (bccVertices.contains(v2)) 
                    subBCC.addEdge(v1, v2, true);
            }
        }

        // 4. Store the completed BCC graph
        bcc.add(subBCC);
    }

}
