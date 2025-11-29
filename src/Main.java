import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Enter code of an IF condition: ");
        Scanner sc = new Scanner(System.in);
        String sourceCode = sc.nextLine();

        Lexer lexer = new Lexer(sourceCode);
        List<Token> tokens = lexer.tokenize();
        for (Token token : tokens) {
            System.out.println(token.type + " " + token.value);
        }

        Parser llParser = new Parser(tokens);
        llParser.parse();

    }
}