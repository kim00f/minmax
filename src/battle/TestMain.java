package battle;

import java.util.List;

public class TestMain {
    public static void main(String[] args) {
        BattleSolver bs = new BattleSolver();
        //Node root = bs.initFromString("3,1,4,2;3,5;A;");
//        System.out.println(root);
//
//        List<Node> kids = bs.children(root);
//
//        System.out.println("children count = " + kids.size());
//        for (Node c : kids) {
//            System.out.println(c.planSoFar + "  ->  " + c);
//        }

        // A wins example
//        Node n1 = bs.initFromString("5,1;0,5;A;"); // A: (5,1), B: (0,5) → B is effectively dead
//        System.out.println("isTerminal(n1) = " + BattleSolver.isTerminal(n1));
//        System.out.println("terminalScore(n1) = " + BattleSolver.terminalScore(n1));

        // B wins example
//        Node n2 = bs.initFromString("0,1;7,5;A;"); // A dead, B alive
//        System.out.println("isTerminal(n2) = " + BattleSolver.isTerminal(n2));
//        System.out.println("terminalScore(n2) = " + BattleSolver.terminalScore(n2));

        //System.out.println(bs.solve("3,1,4,2;3,5;A;", false, true)); // minimax
        System.out.println(bs.solve("3,1,4,2;3,5;A;", true, true));  // alphabeta
    }
}
