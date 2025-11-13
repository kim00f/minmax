package battle;



public class BattleSolver {


    public Node initialNode; // this attribute MUST be used to store the initial node in the search tree

    private static void require(boolean cond, String msg) {
        if (!cond) throw new IllegalArgumentException(msg);
    }

    private static int[][] parseArmy(String part) {
        part = part.trim();
        if (part.isEmpty()) return new int[][]{ new int[0], new int[0] };

        String[] toks = part.split(",");
        require(toks.length % 2 == 0, "Army list must be pairs of health,damage");

        int n = toks.length / 2;
        int[] h = new int[n];
        int[] d = new int[n];
        int k = 0;
        for (int i = 0; i < n; i++) {
            h[i] = Integer.parseInt(toks[k++]);
            d[i] = Integer.parseInt(toks[k++]);
            require(h[i] >= 0 && d[i] >= 0, "Health and damage must be >= 0");
        }
        return new int[][]{ h, d };
    }

    public Node initFromString(String initialStateString) {
        String s = initialStateString.trim();
        require(s.endsWith(";"), "Input must end with ';'");

        // remove last semicolon and split
        String[] parts = s.substring(0, s.length() - 1).split(";");
        require(parts.length >= 2, "Expected format: A-list;B-list;A;");

        String aPart = parts[0].trim();
        String bPart = parts[1].trim();

        int[][] A = parseArmy(aPart);
        int[][] B = parseArmy(bPart);

        Node root = new Node();
        root.hA = A[0];
        root.dA = A[1];
        root.hB = B[0];
        root.dB = B[1];

        // since A always starts
        root.aToMove = true;
        root.planSoFar = "";

        // store it for later use
        this.initialNode = root;
        return root;
    }
    // remove any dead units so indices stay compact
    private static int[][] filterAlive(int[] health, int[] damage) {
        java.util.ArrayList<Integer> h = new java.util.ArrayList<>();
        java.util.ArrayList<Integer> d = new java.util.ArrayList<>();
        for (int i = 0; i < health.length; i++) {
            if (health[i] > 0) { h.add(health[i]); d.add(damage[i]); }
        }
        int[] nh = new int[h.size()];
        int[] nd = new int[d.size()];
        for (int i = 0; i < nh.length; i++) {
            nh[i] = h.get(i);
            nd[i] = d.get(i);
        }
        return new int[][]{ nh, nd };
    }

    // build one child after applying a single attack
// aAttacks = true → A(i) attacks B(j), else B(i) attacks A(j)
    private static Node childAfterAttack(Node n, boolean aAttacks, int attackerIdx, int targetIdx) {
        Node c = new Node();

        // directly use Arrays.copyOf instead of a helper
        c.hA = java.util.Arrays.copyOf(n.hA, n.hA.length);
        c.dA = java.util.Arrays.copyOf(n.dA, n.dA.length);
        c.hB = java.util.Arrays.copyOf(n.hB, n.hB.length);
        c.dB = java.util.Arrays.copyOf(n.dB, n.dB.length);

        if (aAttacks) {
            // A hits B
            c.hB[targetIdx] = Math.max(0, c.hB[targetIdx] - c.dA[attackerIdx]);
            int[][] B = filterAlive(c.hB, c.dB);
            c.hB = B[0];
            c.dB = B[1];
            c.aToMove = false; // now B’s turn
            c.planSoFar = n.planSoFar.isEmpty()
                    ? "A(" + attackerIdx + "," + targetIdx + ")"
                    : n.planSoFar + "," + "A(" + attackerIdx + "," + targetIdx + ")";
        } else {
            // B hits A
            c.hA[targetIdx] = Math.max(0, c.hA[targetIdx] - c.dB[attackerIdx]);
            int[][] A = filterAlive(c.hA, c.dA);
            c.hA = A[0];
            c.dA = A[1];
            c.aToMove = true; // now A’s turn
            c.planSoFar = n.planSoFar.isEmpty()
                    ? "B(" + attackerIdx + "," + targetIdx + ")"
                    : n.planSoFar + "," + "B(" + attackerIdx + "," + targetIdx + ")";
        }

        return c;
    }

    /**
     * Return all legal children of state n (every possible single attack)
     */
    public static java.util.List<Node> children(Node n) {
        java.util.List<Node> out = new java.util.ArrayList<>();
        if (n.aToMove) {
            // A’s turn: each A unit attacks each B unit
            for (int i = 0; i < n.hA.length; i++) {
                for (int j = 0; j < n.hB.length; j++) {
                    out.add(childAfterAttack(n, true, i, j));
                }
            }
        } else {
            // B’s turn: each B unit attacks each A unit
            for (int i = 0; i < n.hB.length; i++) {
                for (int j = 0; j < n.hA.length; j++) {
                    out.add(childAfterAttack(n, false, i, j));
                }
            }
        }
        return out;
    }
    // sum of (non-negative) health values
    private static int sumHealth(int[] health) {
        int s = 0;
        for (int v : health) {
            if (v > 0) s += v;
        }
        return s;
    }

    // a state is terminal if all of A is dead OR all of B is dead
    public static boolean isTerminal(Node n) {
        return sumHealth(n.hA) == 0 || sumHealth(n.hB) == 0;
    }

    // score for a terminal state, assuming A is always the starting player
    public static int terminalScore(Node n) {
        int sumA = sumHealth(n.hA);
        int sumB = sumHealth(n.hB);

        // both dead  → treat as draw with score 0
        if (sumA == 0 && sumB == 0) {
            return 0;
        }

        // if B is dead and A has >0 total health → A wins → positive score
        if (sumB == 0) {
            return sumA;      // A's remaining total health
        }

        // if A is dead and B has >0 total health → B wins → negative score
        if (sumA == 0) {
            return -sumB;     // negative of B's remaining total health
        }

        // if we got here, it's not actually terminal
        throw new IllegalStateException("terminalScore called on non-terminal state");
    }
    // returns an array: [ score, nodesExpanded ]
    private static int[] minimax(Node n) {
        // base case: if the game is over in this state
        if (isTerminal(n)) {
            int s = terminalScore(n);
            // leaf → no children expanded
            return new int[]{ s, 0 };
        }

        boolean isMaxNode = n.aToMove; // A is MAX (true), B is MIN (false)

        int bestScore = isMaxNode ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        String bestPlan = null;
        int nodesHere = 1;  // count this node as expanded

        // generate all children (possible moves)
        java.util.List<Node> kids = children(n);

        for (Node child : kids) {
            int[] childRes = minimax(child);
            int childScore = childRes[0];
            int childNodes = childRes[1];

            nodesHere += childNodes;  // accumulate node count

            if (isMaxNode) {
                // A wants the maximum score
                if (childScore > bestScore) {
                    bestScore = childScore;
                    bestPlan = child.planSoFar; // child's plan already includes full path
                }
            } else {
                // B wants the minimum score
                if (childScore < bestScore) {
                    bestScore = childScore;
                    bestPlan = child.planSoFar;
                }
            }
        }

        // update *this* node's planSoFar to the best continuation
        if (bestPlan != null) {
            n.planSoFar = bestPlan;
        }


        return new int[]{ bestScore, nodesHere };
    }

    // returns [score, nodesExpanded]
    private static int[] alphabeta(Node n, int alpha, int beta) {
        // base case: terminal node
        if (isTerminal(n)) {
            int s = terminalScore(n);
            return new int[]{ s, 0 };
        }

        boolean isMaxNode = n.aToMove; // A is MAX, B is MIN

        int bestScore = isMaxNode ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        String bestPlan = null;
        int nodesHere = 1; // this node is expanded

        java.util.List<Node> kids = children(n);

        for (Node child : kids) {
            int[] childRes = alphabeta(child, alpha, beta);
            int childScore = childRes[0];
            int childNodes = childRes[1];

            nodesHere += childNodes;

            if (isMaxNode) {
                // MAX node: try to increase bestScore / alpha
                if (childScore > bestScore) {
                    bestScore = childScore;
                    bestPlan = child.planSoFar;
                }
                if (bestScore > alpha) alpha = bestScore;
            } else {
                // MIN node: try to decrease bestScore / beta
                if (childScore < bestScore) {
                    bestScore = childScore;
                    bestPlan = child.planSoFar;
                }
                if (bestScore < beta) beta = bestScore;
            }

            // pruning condition
            if (alpha >= beta) {
                break; // no need to look at remaining children
            }
        }

        if (bestPlan != null) {
            n.planSoFar = bestPlan;
        }

        return new int[]{ bestScore, nodesHere };
    }





    public String  solve(String initialStateString, boolean ab, boolean visualize){
        // TODO: implement this function
        // 1) build the initial game state
        Node root = initFromString(initialStateString);

        // 2) choose algorithm: minimax OR alpha-beta
        int[] res;
        if (ab) {
            // alpha-beta pruning version
            res = alphabeta(root, Integer.MIN_VALUE, Integer.MAX_VALUE);
        } else {
            // plain minimax
            res = minimax(root);
        }

        int bestScore = res[0];
        int nodesExpanded = res[1];

        // 3) best plan: updated during minimax/alphabeta inside root.planSoFar
        String plan = root.planSoFar;
        if (plan == null) plan = "";

        // 4) optional visualization
        if (visualize) {
            System.out.println("Initial state: " + root);
            System.out.println("Best plan: " + plan);
            System.out.println("Best score: " + bestScore);
            System.out.println("Nodes expanded: " + nodesExpanded);
        }


        String sol = plan + ";" + bestScore + ";" + nodesExpanded + ";";
        return sol;
    }





}