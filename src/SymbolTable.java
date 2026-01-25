import java.util.HashMap;
import java.util.Map;

public class SymbolTable {
    private final Map<String, String> table = new HashMap<>();

    public void declare(String identifier, String type) {
        if (table.containsKey(identifier))
            throw new RuntimeException("Semantic Error: Variable '" + identifier + "' is already declared");
        table.put(identifier, type);
    }

    public boolean isDeclared(String identifier) {
        return table.containsKey(identifier);
    }

    public String getType(String identifier) {
        return table.get(identifier);
    }
}