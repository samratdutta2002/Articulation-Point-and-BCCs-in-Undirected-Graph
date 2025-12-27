import java.util.*;
import java.io.*;

public class MainClass {

    
    public Graph<Vertex> buildGraphFromFile(String filename) {

        Graph<Vertex> graph = new Graph<>();
        Map<String, Vertex> vertexMap = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {

            String line;
            while ((line = br.readLine()) != null) {

                line = line.trim();

                // Skip empty lines or comments
                if (line.isEmpty() || line.startsWith("#"))
                    continue;

                // Split on whitespace (space, tab, etc.)
                String[] parts = line.split("\\s+");

                // Expect exactly two tokens per edge
                if (parts.length < 2)
                    continue;

                String uLabel = parts[0];
                String vLabel = parts[1];

                // Create Vertex objects lazily
                Vertex u = vertexMap.computeIfAbsent(
                        uLabel, label -> new Vertex(label)
                );

                Vertex v = vertexMap.computeIfAbsent(
                        vLabel, label -> new Vertex(label)
                );

                // Assume UNDIRECTED graph (Facebook, SNAP datasets)
                graph.addEdge(u, v, true);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return graph;
    }

    public static void main(String args[]){

        MainClass obj = new MainClass();

        
        //String filename = "/Users/samratdutta/Desktop/Sem 3/Bi connected Components/Graph Files/facebook_combined.txt";
        //String filename = "/Users/samratdutta/Desktop/Sem 3/Bi connected Components/Graph Files/graphKn.txt"; // AP: 0, BCC: 1
        //String filename = "/Users/samratdutta/Desktop/Sem 3/Bi connected Components/Graph Files/Tree.txt"; // AP: 8, BCC: 9
        //String filename = "/Users/samratdutta/Desktop/Sem 3/Bi connected Components/Graph Files/RingwithLeaves.txt"; // AP: 2, BCC: 3
        //String filename = "/Users/samratdutta/Desktop/Sem 3/Bi connected Components/Graph Files/mediumGraph.txt";
        //String filename = "/Users/samratdutta/Desktop/Sem 3/Bi connected Components/Graph Files/smallGraph.txt";

        
        Graph<Vertex> graph = obj.buildGraphFromFile(filename);

        System.out.println("Vertex Count: " + graph.vertexCount());
        System.out.println("Edge Count: " + graph.edgeCount() + "\n");
        //System.out.println("\nAdjacency List\n" + graph + "\n\n");

        BiConnected bc = new BiConnected(graph);
        List<Graph<Vertex>> bcc = bc.computeBCC(false);

        System.out.println("Total Components in graph: " + bc.componentCount());
        System.out.println("\nArticulation Points Count: " + bc.articulationCount());
        System.out.println("BCCs Count: " + bcc.size() + "\n");

        System.out.println("\nArticulation Points: " + bc.getArticulationPoints());
        //for(Graph<Vertex> G: bcc)
        //    System.out.println("\n" + G);
        (new GraphGUI(false)).visualiseBCC(graph, bcc, bc.getArticulationPoints(), bc.getDfsNo(), bc.getLowPt());

    }

}