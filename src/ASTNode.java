import java.util.ArrayList;
import java.util.List;

public class ASTNode {
    String name, value, type;
    List<ASTNode> children;
    ASTNode parent;
    boolean isDeclarationIdentifier = false;

    public ASTNode(String name) {
        this.name = name;
        this.value = null;
        this.type = null;
        this.children = new ArrayList<>();
    }

    public void addChild(ASTNode child) {
        child.parent = this;
        children.add(child);
    }
}