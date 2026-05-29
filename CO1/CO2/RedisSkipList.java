public class RedisSkipList {
    static final int MAX_LEVEL = 16;
    static int currentLevel = 0;
    static SkipNode head = new SkipNode(Integer.MIN_VALUE, null, MAX_LEVEL);
    
    // Using the exact deterministic level sequence required by the exam question
    static int[] deterministicLevels = {2, 1, 3, 1, 2, 4, 1, 2};
    static int insertCount = 0;

    static class SkipNode {
        int score;
        String member;
        SkipNode[] forward;

        SkipNode(int score, String mem, int level) {
            this.score = score;
            this.member = mem;
            this.forward = new SkipNode[level + 1];
        }
    }

    static int getDeterministicLevel() {
        if (insertCount < deterministicLevels.length) {
            return deterministicLevels[insertCount++];
        }
        return 0; 
    }

    static SkipNode search(int score) {
        SkipNode cur = head;
        for (int i = currentLevel; i >= 0; i--) {
            while (cur.forward[i] != null && cur.forward[i].score < score) {
                cur = cur.forward[i];
            }
        }
        cur = cur.forward[0];
        if (cur != null && cur.score == score) return cur;
        return null;
    }

    static void insert(int score, String member) {
        SkipNode[] update = new SkipNode[MAX_LEVEL + 1];
        SkipNode cur = head;

        for (int i = currentLevel; i >= 0; i--) {
            while (cur.forward[i] != null && cur.forward[i].score < score) {
                cur = cur.forward[i];
            }
            update[i] = cur;
        }

        int lvl = getDeterministicLevel();

        if (lvl > currentLevel) {
            for (int i = currentLevel + 1; i <= lvl; i++) update[i] = head;
            currentLevel = lvl;
        }

        SkipNode node = new SkipNode(score, member, lvl);

        for (int i = 0; i <= lvl; i++) {
            node.forward[i] = update[i].forward[i];
            update[i].forward[i] = node;
        }
        
        System.out.println("Inserted: " + member + " \t| Score: " + score + " \t| Tower Height: " + lvl);
    }

    public static void main(String[] args) {
        System.out.println("--- Redis ZSET Skip List Implementation ---");
        System.out.println("Building leaderboard...\n");
        
        insert(1200, "Alice");
        insert(980, "Bob");
        insert(1450, "Carol");
        insert(870, "Dave");
        insert(1100, "Eve");
        insert(1300, "Frank");
        insert(950, "Grace");
        insert(1380, "Henry");

        System.out.println("\n--- Testing Search ---");
        System.out.println("Searching for Alice (Target Score = 1200)...");
        SkipNode result = search(1200);
        
        if (result != null) {
            System.out.println("SUCCESS: Found user '" + result.member + "' with score " + result.score);
        } else {
            System.out.println("FAILED: User not found.");
        }
    }
}
