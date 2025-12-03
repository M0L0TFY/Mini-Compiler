import java.util.ArrayList;
import java.util.List;

public class ASTNode{
    String name, value; //name: KEYWORD, value: if
    List<ASTNode> children;

    public ASTNode(String name){
        this.name = name;
        this.value = null;
        this.children = new ArrayList<>();
    }

    public void addChild(ASTNode child){
        children.add(child);
    }
}
