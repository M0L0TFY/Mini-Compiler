import java.util.List;

public class CodeGenerator {
    private int labelCounter = 1;
    private final List<Token> tokens;

    public CodeGenerator(List<Token> tokens) {
        this.tokens = tokens;
    }

    public void generate(ASTNode root) {
        generateIf(root);
    }

    private void generateIf(ASTNode root) {
        ASTNode condition = findNode(root, "Condition");

        int elseLabel = labelCounter++;
        int endLabel = labelCounter++;

        generateCondition(condition, elseLabel);
        generateAssignmentsBeforeElse();
        System.out.println("JMP L" + endLabel);
        System.out.println("L" + elseLabel + ":");
        generateAssignmentsAfterElse();
        System.out.println("L" + endLabel + ":");
    }

    private void generateAssignmentsBeforeElse() {
        boolean insideIf = false;

        for (int i = 0; i < tokens.size() - 2; i++) {
            if ("{".equals(tokens.get(i).value)) {
                insideIf = true;
                continue;
            }
            if ("else".equals(tokens.get(i).value))
                break;

            if (insideIf &&
                    tokens.get(i).type == TokenType.IDENTIFIER &&
                    tokens.get(i + 1).type == TokenType.OPERATOR &&
                    "=".equals(tokens.get(i + 1).value) &&
                    tokens.get(i + 2).type == TokenType.LITERAL) {

                System.out.println("MOV " +
                        tokens.get(i).value + ", " +
                        tokens.get(i + 2).value);
            }
        }
    }

    private void generateAssignmentsAfterElse() {
        boolean insideElse = false;

        for (int i = 0; i < tokens.size() - 2; i++) {
            if ("else".equals(tokens.get(i).value)) {
                insideElse = true;
                continue;
            }

            if (insideElse &&
                    tokens.get(i).type == TokenType.IDENTIFIER &&
                    tokens.get(i + 1).type == TokenType.OPERATOR &&
                    "=".equals(tokens.get(i + 1).value) &&
                    tokens.get(i + 2).type == TokenType.LITERAL) {

                System.out.println("MOV " +
                        tokens.get(i).value + ", " +
                        tokens.get(i + 2).value);
            }
        }
    }


    private void generateCondition(ASTNode condition, int label) {
        if (condition == null || condition.children.size() < 3) return;

        ASTNode left = condition.children.get(0);
        ASTNode operator = condition.children.get(1);
        ASTNode right = condition.children.get(2);

        String lhs = extractValue(left);
        String op = extractValue(operator);
        String rhs = extractValue(right);

        System.out.println("LOAD R1, " + lhs);
        System.out.println("CMP R1, " + rhs);

        switch (op) {
            case ">":  System.out.println("JLE L" + label); break;
            case "<":  System.out.println("JGE L" + label); break;
            case "==": System.out.println("JNE L" + label); break;
            case "!=": System.out.println("JE L" + label);  break;
        }
    }

    private ASTNode findNode(ASTNode node, String name) {
        if (node == null) return null;
        if (name.equals(node.name)) return node;
        for (ASTNode child : node.children) {
            ASTNode found = findNode(child, name);
            if (found != null) return found;
        }
        return null;
    }

    private String extractValue(ASTNode node) {
        if (node.value != null) return node.value;
        for (ASTNode child : node.children) {
            String v = extractValue(child);
            if (v != null) return v;
        }
        return null;
    }
}