public class SemanticAnalyzer {

    private final SymbolTable symbolTable = new SymbolTable();

    public void analyze(ASTNode root) {
        // PASS 1: collect declarations
        collectDeclarations(root);

        // PASS 2: check usage and types
        checkSemantics(root);
        System.out.println("Semantic Analysis Passed");
    }

    //================= PASS 1 =================
    private void collectDeclarations(ASTNode node) {
        if (node == null) return;
        if ("Declaration".equals(node.name)) {
            handleDeclaration(node);
            return;
        }
        for (ASTNode child : node.children) {
            collectDeclarations(child);
        }
    }

    private void handleDeclaration(ASTNode node) {
        String declaredType = null;
        String varName = null;

        for (ASTNode child : node.children) {
            if ("Declarator".equals(child.name)) {
                if (!child.children.isEmpty())
                    declaredType = child.children.get(0).name;
            }

            if ("Identifier".equals(child.name)) {
                child.isDeclarationIdentifier = true;
                varName = child.value;
            }
        }

        if (declaredType != null && varName != null)
            symbolTable.declare(varName, declaredType);

        for (ASTNode child : node.children) {
            if ("Declaration2".equals(child.name))
                validateAssignment(child, declaredType, varName);
        }
    }


    //================= PASS 2 =================
    private void checkSemantics(ASTNode node) {
        if (node == null) return;
        if ("Identifier".equals(node.name) && !node.isDeclarationIdentifier)
            checkIdentifierUsage(node);

        for (ASTNode child : node.children) {
            checkSemantics(child);
        }
    }

    private void validateAssignment(ASTNode decl2, String targetType, String varName) {
        for (ASTNode child : decl2.children) {
            if ("Term".equals(child.name)) {
                String assignedType = inferType(child);

                if ("int".equals(targetType) && "float".equals(assignedType))
                    throw new RuntimeException("Semantic Error: Can't assign Float to Int variable");
            }
        }
    }

    private String inferType(ASTNode termNode) {
        if (termNode.children.isEmpty()) return "unknown";

        ASTNode valueNode = termNode.children.get(0);

        if ("Literal".equals(valueNode.name)) {
            if (valueNode.value != null && valueNode.value.contains("."))
                return "float";
            return "int";
        }

        if ("Identifier".equals(valueNode.name)) {
            if (symbolTable.isDeclared(valueNode.value))
                return symbolTable.getType(valueNode.value);
        }

        return "unknown";
    }

    private void checkIdentifierUsage(ASTNode node) {
        String name = node.value;
        if (name == null) return;

        if (!symbolTable.isDeclared(name))
            throw new RuntimeException("Semantic Error: Variable '" + name + "' not declared");
    }
}
