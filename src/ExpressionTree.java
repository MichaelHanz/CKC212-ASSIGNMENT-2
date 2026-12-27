import java.util.Map;
import java.util.Stack;

public class ExpressionTree {

    private Node root;

    /*
     * Constructs an ExpressionTree by parsing a postfix expression string.
     */
    public ExpressionTree(String postfix) {
        this.root = buildTree(postfix);
    }

    /*
     * Builds the expression tree using a Stack to preserve operand order.
     */
    private Node buildTree(String postfix) {
        if (postfix == null || postfix.trim().isEmpty()) {
            throw new IllegalArgumentException("Postfix expression cannot be null or empty.");
        }

        String[] tokens = postfix.trim().split("\\s+");
        Stack<Node> stack = new Stack<>();

        for (String token : tokens) {
            if (isOperator(token)) {
                if (stack.size() < 2) {
                    throw new IllegalArgumentException(
                            "Invalid postfix expression: operator '" + token
                                    + "' requires 2 operands, found " + stack.size() + ".");
                }
                Node right = stack.pop();
                Node left = stack.pop();
                stack.push(new Node(token, left, right));
            } else if (isNumber(token)) {
                double value = Double.parseDouble(token);
                if (!Double.isFinite(value)) {
                    throw new IllegalArgumentException(
                            "Numeric value is not a real number: '" + token + "'.");
                }
                stack.push(new Node(value));
            } else if (isVariable(token)) {
                stack.push(new Node(token));
            } else {
                throw new IllegalArgumentException(
                        "Invalid input in postfix expression: '" + token + "'.");
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException(
                    "Invalid postfix expression: expected 1 root node, but found "
                            + stack.size() + " leftover nodes on the stack.");
        }

        return stack.pop();
    }

    /*
     * Returns the root node of this expression tree
     */
    public Node getRoot() {
        return root;
    }
    /*
     * Evaluates this expression tree using the provided variable values,
     * printing each calculation and the final result.
     */
    public double evaluate(Map<String, Double> variables) {
        if (root == null) {
            throw new IllegalStateException("Expression tree is empty.");
        }
        double result = evaluateNode(root, variables);
        System.out.println("Final result: " + result);
        return result;
    }

    /*
     * Recursively evaluates a subtree in post-order traversal (left, right, then parent).
     */
    private double evaluateNode(Node node, Map<String, Double> variables) {
        return switch (node.getType()) {
            case NUMBER -> node.getValue();
            case VARIABLE -> {
                String name = node.getVariable();
                if (variables == null || !variables.containsKey(name)) {
                    throw new IllegalArgumentException(
                            "Missing value for variable '" + name + "' in variable map.");
                }
                Double varValue = variables.get(name);
                if (varValue == null || !Double.isFinite(varValue)) {
                    throw new IllegalArgumentException(
                            "Variable '" + name + "' must have a finite numeric value.");
                }
                double normalized = (varValue == 0.0) ? 0.0 : varValue;
                System.out.println("  " + name + " -> " + normalized);
                yield normalized;
            }
            case OPERATOR -> {
                double leftVal = evaluateNode(node.getLeft(), variables);
                double rightVal = evaluateNode(node.getRight(), variables);
                String op = node.getOperator();
                double result = applyOperator(op, leftVal, rightVal);
                System.out.println("  " + leftVal + " " + op + " " + rightVal + " = " + result);
                yield result;
            }
        };
    }

    /*
     * Simplifies this expression tree in place by folding constant-only subtrees
     * into single numeric leaf nodes, leaving variable subtrees intact.
     */
    public void simplify() {
        if (root == null) {
            throw new IllegalStateException("Expression tree is empty.");
        }
        root = simplifyNode(root);
    }


    /*
     * Recursively simplifies a subtree in post-order (bottom-up).
     * Simplifies both children first so nested constant subtrees fold in one pass.
     */
    private Node simplifyNode(Node node) {
        // Base case: numeric and variable leaves cannot be simplified further
        if (node.isLeaf()) {
            return node;
        }

        // Post-order step: simplify left and right children before checking this node
        Node simplifiedLeft = simplifyNode(node.getLeft());
        Node simplifiedRight = simplifyNode(node.getRight());
        node.setLeft(simplifiedLeft);
        node.setRight(simplifiedRight);

        // Fold only when both simplified children are numeric leaves
        if (simplifiedLeft.getType() == Node.NodeType.NUMBER
                && simplifiedRight.getType() == Node.NodeType.NUMBER) {
            double leftVal = simplifiedLeft.getValue();
            double rightVal = simplifiedRight.getValue();
            String op = node.getOperator();

            double result = applyOperator(op, leftVal, rightVal);
            System.out.println("  Folded: " + leftVal + " " + op + " " + rightVal + " -> " + result);
            return new Node(result);
        }

        // At least one child still depends on a variable; keep this operator node
        return node;
    }

    /*
     * Performs a prefix (pre-order: Node, Left, Right) traversal,
     * prints the result, and returns the space-separated token string.
     */
    public String prefixTraversal() {
        if (root == null) {
            throw new IllegalStateException("Expression tree is empty.");
        }
        StringBuilder sb = new StringBuilder();
        buildPrefix(root, sb);
        String result = sb.toString();
        System.out.println("Prefix:  " + result);
        return result;
    }

    /*
     * Performs an infix (in-order: Left, Node, Right) traversal with full
     * parenthesis around every operator subtree, prints the result,
     * and returns it.
     */
    public String infixTraversal() {
        if (root == null) {
            throw new IllegalStateException("Expression tree is empty.");
        }
        StringBuilder sb = new StringBuilder();
        buildInfix(root, sb);
        String result = sb.toString();
        System.out.println("Infix:   " + result);
        return result;
    }

    /*
     * Performs a postfix (post-order: Left, Right, Node) traversal,
     * prints the result, and returns the space-separated token string.
     */
    public String postfixTraversal() {
        if (root == null) {
            throw new IllegalStateException("Expression tree is empty.");
        }
        StringBuilder sb = new StringBuilder();
        buildPostfix(root, sb);
        String result = sb.toString();
        System.out.println("Postfix: " + result);
        return result;
    }

    private void buildPrefix(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        if (!sb.isEmpty()) {
            sb.append(' ');
        }
        sb.append(formatNode(node));        // V: Visit node
        buildPrefix(node.getLeft(), sb);    // L: Traverse left subtree
        buildPrefix(node.getRight(), sb);   // R: Traverse right subtree
    }

    private void buildInfix(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        if (node.isLeaf()) {
            sb.append(formatNode(node));
            return;
        }
        sb.append('(');
        buildInfix(node.getLeft(), sb);                        // L: Traverse left subtree
        sb.append(' ').append(node.getOperator()).append(' '); // V: Visit operator
        buildInfix(node.getRight(), sb);                       // R: Traverse right subtree
        sb.append(')');
    }

    private void buildPostfix(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        buildPostfix(node.getLeft(), sb);   // L: Traverse left subtree
        buildPostfix(node.getRight(), sb);  // R: Traverse right subtree
        if (!sb.isEmpty()) {
            sb.append(' ');
        }
        sb.append(formatNode(node));        // V: Visit node
    }

    /*
     * Converts a node to its display string using plain decimal formatting.
     */
    private String formatNode(Node node) {
        return switch (node.getType()) {
            case NUMBER -> String.valueOf(node.getValue());
            case VARIABLE -> node.getVariable();
            case OPERATOR -> node.getOperator();
        };
    }

    /*
     * Applies a binary arithmetic operator to two operands.
     */
    private double applyOperator(String op, double leftVal, double rightVal) {
        double result = switch (op) {
            case "+" -> leftVal + rightVal;
            case "-" -> leftVal - rightVal;
            case "*" -> leftVal * rightVal;
            case "/" -> {
                if (rightVal == 0.0) {
                    throw new ArithmeticException(
                            "Division by zero: " + leftVal + " / " + rightVal);
                }
                yield leftVal / rightVal;
            }
            default -> throw new IllegalStateException("Unsupported operator: " + op);
        };

        if (!Double.isFinite(result)) {
            throw new ArithmeticException(
                    "Operation overflowed to a non real value: "
                            + leftVal + " " + op + " " + rightVal);
        }
        return (result == 0.0) ? 0.0 : result;
    }

    private static boolean isOperator(String token) {
        return "+".equals(token) || "-".equals(token) || "*".equals(token) || "/".equals(token);
    }

    private static boolean isNumber(String token) {
        // Matches integers, negative numbers, and decimals
        // Rejects standalone "-", Java suffixes (3d, 3f), NaN, and Infinity
        return token.matches("-?(\\d+(\\.\\d+)?|\\.\\d+)");
    }

    private static boolean isVariable(String token) {
        // Matches the identifier rule enforced in Node(String variable)
        return token.matches("[A-Za-z_][A-Za-z0-9_]*");
    }
}