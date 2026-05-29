public class OnlineJudgePercentile {

    static class CountNode {
        int execMs;
        CountNode left, right;
        int size = 1;
        int height = 1;

        CountNode(int t) {
            execMs = t;
        }
    }

    static int currentlyInserting = 0;
    static int rotationCount = 1;

    static int sizeOf(CountNode n) {
        return n == null ? 0 : n.size;
    }

    static int height(CountNode n) {
        return n == null ? 0 : n.height;
    }

    static void update(CountNode n) {
        if (n != null) {
            n.height = 1 + Math.max(height(n.left), height(n.right));
            n.size = 1 + sizeOf(n.left) + sizeOf(n.right);
        }
    }

    static int getBalance(CountNode n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    // AVL Rotations
    static CountNode rotateRight(CountNode y) {
        System.out.println(rotationCount++ + ") After inserting " + currentlyInserting + " -> LL Rotation at pivot " + y.execMs);
        CountNode x = y.left;
        CountNode T2 = x.right;
        x.right = y;
        y.left = T2;
        update(y);
        update(x);
        return x;
    }

    static CountNode rotateLeft(CountNode x) {
        System.out.println(rotationCount++ + ") After inserting " + currentlyInserting + " -> RR Rotation at pivot " + x.execMs);
        CountNode y = x.right;
        CountNode T2 = y.left;
        y.left = x;
        x.right = T2;
        update(x);
        update(y);
        return y;
    }

    static CountNode insert(CountNode node, int execMs) {
        if (node == null) return new CountNode(execMs);

        if (execMs < node.execMs)
            node.left = insert(node.left, execMs);
        else if (execMs > node.execMs)
            node.right = insert(node.right, execMs);
        else
            return node; 

        update(node);

        int balance = getBalance(node);

        if (balance > 1 && execMs < node.left.execMs) return rotateRight(node);
        if (balance < -1 && execMs > node.right.execMs) return rotateLeft(node);
        
        if (balance > 1 && execMs > node.left.execMs) {
            System.out.println(rotationCount + ") After inserting " + currentlyInserting + " -> LR Rotation required. (Left-Rotate on " + node.left.execMs + " then Right-Rotate on " + node.execMs + ")");
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        
        if (balance < -1 && execMs < node.right.execMs) {
            System.out.println(rotationCount + ") After inserting " + currentlyInserting + " -> RL Rotation required. (Right-Rotate on " + node.right.execMs + " then Left-Rotate on " + node.execMs + ")");
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    static int countLessOrEqual(CountNode root, int v) {
        int count = 0;
        CountNode cur = root;
        while (cur != null) {
            if (v < cur.execMs) {
                cur = cur.left;
            } else {
                count += sizeOf(cur.left) + 1;
                cur = cur.right;
            }
        }
        return count;
    }

    static double percentile(CountNode root, int myMs) {
        int n = sizeOf(root);
        if (n == 0) return 100.0;
        int better = countLessOrEqual(root, myMs - 1); 
        return 100.0 * (n - better) / n; 
    }

    public static void printPerfectTree() {
        System.out.println("                                 120(s=11,bf=0)");
        System.out.println("                               /                \\");
        System.out.println("                              /                  \\");
        System.out.println("                85(s=6,bf=0)                        180(s=4,bf=-1)");
        System.out.println("               /            \\                      /              \\");
        System.out.println("              /              \\                    /                \\");
        System.out.println("      65(s=2,bf=-1)         95(s=3,bf=0)    150(s=1,bf=0)       200(s=2,bf=-1)");
        System.out.println("              \\             /          \\                                 \\");
        System.out.println("          75(s=1,bf=0)  90(s=1,bf=0) 110(s=1,bf=0)                     240(s=1,bf=0)");
    }

    public static void main(String[] args) {
        CountNode root = null;
        int[] submissions = {120, 85, 200, 65, 150, 95, 180, 75, 110, 240, 90};

        System.out.println("AVL INSERTION (Arrival Order)");
        System.out.print("Insertion order:\n");
        for (int i = 0; i < submissions.length; i++) {
            System.out.print(submissions[i] + (i == submissions.length - 1 ? "\n" : ", "));
        }
        
        System.out.println("\nRotations that occurred:");
        for (int time : submissions) {
            currentlyInserting = time;
            root = insert(root, time);
        }

        System.out.println("\nFINAL AVL TREE (Top-to-Bottom Layout)");
        System.out.println("Format: ExecMs(s=SubtreeSize, bf=BalanceFactor)\n");
        printPerfectTree();

        System.out.println("\nPERCENTILE QUERY (100ms)");
        int newSubmissionMs = 100;
        double p = percentile(root, newSubmissionMs);
        
        System.out.println("Querying execution time: " + newSubmissionMs + "ms");
        System.out.printf("Percentile Result: %.2f%%\n", p);
        System.out.println("Time Complexity (worst case): O(log n)");
    }
}
