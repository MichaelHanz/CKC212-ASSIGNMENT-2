/**
 * Represents a node in a binary expression tree.
 * Each node is one of three types: a numeric leaf, a variable leaf,
 * or a binary operator internal node (+, -, *, /).
 */
public class Node {

    /**
     * Initializing the type of inputs in the node class
     */
    public enum NodeType {
        NUMBER,
        VARIABLE,
        OPERATOR
    }

    private final NodeType type;
    private final double value;
    private final String variable;
    private final String operator;
    private Node left;
    private Node right;

    /*
     * Creates a numeric leaf node.
     */
    public Node(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("The input must be a real number: " + value);
        }
        this.type = NodeType.NUMBER;
        this.variable = null;
        this.operator = null;
        this.left = null;
        this.right = null;

        //
        if(value == 0.0){
            this.value = 0.0;
        }
        else{
            this.value = value;
        }
    }

    /*
     * Creates a variable leaf node.
     */
    public Node(String variable) {
        //Expression for checking if an input is a char or variable
        if (variable == null || !variable.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw new IllegalArgumentException("Invalid variable name: " + variable);
        }
        this.type = NodeType.VARIABLE;
        this.value = 0.0;
        this.variable = variable;
        this.operator = null;
        this.left = null;
        this.right = null;
    }

    /*
     * Creates a binary operator node with left and right child subtrees.
     */
    public Node(String operator, Node left, Node right) {

        if (!isValidOperator(operator)) {
            throw new IllegalArgumentException("Unsupported operator: " + operator);
        }
        if (left == null || right == null) {
            throw new IllegalArgumentException("Operator node must contain non-null left and right children.");
        }
        this.type = NodeType.OPERATOR;
        this.value = 0.0;
        this.variable = null;
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    private static boolean isValidOperator(String op) {
        return "+".equals(op) || "-".equals(op) || "*".equals(op) || "/".equals(op);
    }

    /*
     * Checks whether this node is a leaf (numeric or variable node).
     */
    public boolean isLeaf() {
        return type != NodeType.OPERATOR;
    }

    /*
     * Returns the type of this node (NUMBER,VARIABLE OR OPERATOR).
     */
    public NodeType getType() {
        return type;
    }

    /*
     * Returns the numeric value of this leaf node.
     */
    public double getValue() {
        if (type != NodeType.NUMBER) {
            throw new IllegalStateException("Node is not a numeric leaf: " + this);
        }
        return value;
    }

    /*
     * Returns the variable name of this leaf node.
     */
    public String getVariable() {
        if (type != NodeType.VARIABLE) {
            throw new IllegalStateException("Node is not a variable leaf: " + this);
        }
        return variable;
    }

    /*
     * Returns the binary operator symbol of this internal node.
     */
    public String getOperator() {
        if (type != NodeType.OPERATOR) {
            throw new IllegalStateException("Node is not an operator node: " + this);
        }
        return operator;
    }

    /*
     * Returns the left child node, or null if this node is a leaf.
     */
    public Node getLeft() {
        return left;
    }

    /*
     * Returns the right child node, or null if this node is a leaf.
     */
    public Node getRight() {
        return right;
    }

    /*
     * Updates the left child subtree of an operator node.
     */
    public void setLeft(Node left) {
        if (isLeaf()) {
            throw new IllegalStateException("Cannot set a child on a leaf node.");
        }
        if (left == null) {
            throw new IllegalArgumentException("Left child cannot be null.");
        }
        this.left = left;
    }

    /*
     * Updates the right child subtree of an operator node.
     */
    public void setRight(Node right) {
        if (isLeaf()) {
            throw new IllegalStateException("Cannot set a child on a leaf node.");
        }
        if (right == null) {
            throw new IllegalArgumentException("Right child cannot be null.");
        }
        this.right = right;
    }

    /*
     * Formats this node's token for display and traversals.
     * Whole numbers are printed without a trailing ".0".
     */
    @Override
    public String toString() {
        return switch (type) {
            case NUMBER -> (value == Math.floor(value) && Math.abs(value) < 1000000000)
                    ? String.valueOf((long) value)
                    : String.valueOf(value);
            case VARIABLE -> variable;
            case OPERATOR -> operator;
        };
    }
}