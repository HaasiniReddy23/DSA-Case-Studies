import java.util.*;

public class BoruvkaMST {
    static String[] cities = {"NYC", "LON", "FRA", "SIN", "TOK", "SYD", "MUM", "SAO"};

    static class Edge {
        int u, v, weight;
        Edge(int u, int v, int w) {
            this.u = u; this.v = v; this.weight = w;
        }
        @Override
        public String toString() {
            return cities[u] + "-" + cities[v] + " ($" + weight + "M)";
        }
    }

    static class UnionFind {
        int[] parent, rank;
        UnionFind(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i; // MakeSet
        }
        int find(int x) {
            if (parent[x] != x) parent[x] = find(parent[x]); // Path compression
            return parent[x];
        }
        boolean union(int a, int b) {
            int rootA = find(a), rootB = find(b);
            if (rootA == rootB) return false;
            
            // Union by rank
            if (rank[rootA] < rank[rootB]) {
                int temp = rootA; rootA = rootB; rootB = temp;
            }
            parent[rootB] = rootA;
            if (rank[rootA] == rank[rootB]) rank[rootA]++;
            return true;
        }
    }

    static List<Edge> boruvka(int n, List<Edge> edges) {
        UnionFind uf = new UnionFind(n);
        List<Edge> mst = new ArrayList<>();
        int components = n;
        int phase = 1;

        System.out.println("Start state: " + n + " isolated components, one per vertex.");

        while (components > 1) {
            System.out.println("\n--- PHASE " + phase + " ---");
            Edge[] cheapest = new Edge[n]; // Indexed by component root

            // 1. Find cheapest outgoing edge for each component
            for (Edge e : edges) {
                int set1 = uf.find(e.u);
                int set2 = uf.find(e.v);

                if (set1 != set2) {
                    if (cheapest[set1] == null || e.weight < cheapest[set1].weight)
                        cheapest[set1] = e;
                    if (cheapest[set2] == null || e.weight < cheapest[set2].weight)
                        cheapest[set2] = e;
                }
            }

            boolean progress = false;
            System.out.println("Min-cost outgoing edges selected by active components:");

            // 2. Add the cheapest edges to MST and merge components
            for (int i = 0; i < n; i++) {
                if (cheapest[i] != null) {
                    int set1 = uf.find(cheapest[i].u);
                    int set2 = uf.find(cheapest[i].v);

                    if (set1 != set2) {
                        progress = true;
                        mst.add(cheapest[i]);
                        uf.union(set1, set2);
                        System.out.println(" -> Component root " + cities[i] + " selected " + cheapest[i]);
                        components--;
                    }
                }
            }

            if (!progress) break; 

            System.out.println("Component merger result: " + components + " components remaining.");
            phase++;
        }

        System.out.println("\nTotal phases used: " + (phase - 1));
        return mst;
    }

    public static void main(String[] args) {
        System.out.println("=== Borůvka's MST - ISP Peering Plan ===\n");
        int n = 8;
        
        // Edge list exactly as defined in the exam paper
        List<Edge> edges = Arrays.asList(
            new Edge(0, 1, 4),  // NYC-LON
            new Edge(0, 2, 7),  // NYC-FRA
            new Edge(0, 7, 5),  // NYC-SAO
            new Edge(1, 2, 2),  // LON-FRA
            new Edge(1, 6, 9),  // LON-MUM
            new Edge(2, 6, 6),  // FRA-MUM
            new Edge(2, 4, 11), // FRA-TOK
            new Edge(3, 4, 3),  // SIN-TOK
            new Edge(3, 6, 4),  // SIN-MUM
            new Edge(4, 5, 5),  // TOK-SYD
            new Edge(5, 3, 6),  // SYD-SIN
            new Edge(6, 7, 13)  // MUM-SAO
        );

        List<Edge> finalMST = boruvka(n, edges);

        System.out.println("\n--- FINAL MST EDGES ---");
        int totalCost = 0;
        for (Edge e : finalMST) {
            System.out.println(e);
            totalCost += e.weight;
        }
        System.out.println("\nTotal Backbone Cost: $" + totalCost + "M");
        System.out.println("Time Complexity: O(E log V) overall.");
    }
}
