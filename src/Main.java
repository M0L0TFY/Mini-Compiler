import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Enter code of an IF condition: ");
        Scanner sc = new Scanner(System.in);
        String sourceCode = sc.nextLine();

        System.out.println("LEXICAL SCANNER PHASE");
        Lexer lexer = new Lexer(sourceCode);
        List<Token> tokens = lexer.tokenize();
        for (Token token : tokens) {
            System.out.println(token.type + " " + token.value);
        }

        System.out.println("SYNTAX ANALYSIS PHASE");
        Parser llParser = new Parser(tokens);
        ASTNode root = llParser.parse();

        System.out.println("SEMANTIC ANALYSIS PHASE");
        SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
        semanticAnalyzer.analyze(root);

        System.out.println("TARGET CODE GENERATION PHASE");
        CodeGenerator generator = new CodeGenerator(tokens);
        generator.generate(root);
    }
}

