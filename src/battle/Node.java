package battle;


public class Node {

    //you can add a state representation attribute or any other attributes you need
    public int value;

    public int[] hA;
    public int[] dA;

    public int[] hB;
    public int[] dB;

    public boolean aToMove;

    public String planSoFar;




    public int getValue() {
        // you are allowed to modify this implementation, but it must return the value of this node.
        return value;
    }

    public Node() {
        this.planSoFar = "";
    }

    @Override
    public String toString() {
        return "A h=" + java.util.Arrays.toString(hA) +
                " d=" + java.util.Arrays.toString(dA) +
                " | B h=" + java.util.Arrays.toString(hB) +
                " d=" + java.util.Arrays.toString(dB) +
                " | turn=" + (aToMove ? "A" : "B") ;

    }
}