import java.util.ArrayList;
import java.util.List;

public class Lexer {
    private final String sourceCode;
    private int currentPosition = 0;
    private final List<Token> tokenList = new ArrayList<>();

    public Lexer(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public List<Token> tokenize() {
        while(currentPosition < sourceCode.length()) {
            char current = sourceCode.charAt(currentPosition);

            if (current == ' ')
                currentPosition++;
            else if (current == ';'){
                tokenList.add(new Token(TokenType.SEMICOLON, ";"));
                currentPosition++;
            }
            else if (Character.isDigit(current))
                tokenList.add(scanNumber());
            else if (Character.isLetter(current) || current == '_' || current == '$')
                tokenList.add(scanWord());
            else if (current == '(' || current == ')' || current == '{' || current == '}'){
                tokenList.add(new Token(TokenType.PUNCTUATION, String.valueOf(current)));
                currentPosition++;
            }
            else
                tokenList.add(scanOperator());
        }
        return tokenList;
    }

    private Token scanWord(){
        int start = currentPosition;
        while(currentPosition < sourceCode.length() && (Character.isLetterOrDigit(sourceCode.charAt(currentPosition)) ||
                sourceCode.charAt(currentPosition) == '_' || sourceCode.charAt(currentPosition) == '$')) {
            currentPosition++;
        }
        String word = sourceCode.substring(start, currentPosition);
        if (word.equals("if") || word.equals("else"))
            return new Token(TokenType.KEYWORD, word);
        if (word.equals("int") || word.equals("float") || word.equals("double"))
            return new Token(TokenType.DECLARATOR, word);
        else
            return new Token(TokenType.IDENTIFIER, word);
    }

    private Token scanNumber(){
        int start = currentPosition;
        while(currentPosition < sourceCode.length() && Character.isDigit(sourceCode.charAt(currentPosition))) {
            currentPosition++;
        }
        if (currentPosition < sourceCode.length() && sourceCode.charAt(currentPosition) == '.') {
            currentPosition++;
            while (currentPosition < sourceCode.length() && Character.isDigit(sourceCode.charAt(currentPosition))) {
                currentPosition++;
            }
        }
        String number = sourceCode.substring(start, currentPosition);
        return new Token(TokenType.LITERAL, number);
    }

    private Token scanOperator() {
        char current = sourceCode.charAt(currentPosition);
        if (currentPosition + 1 < sourceCode.length()) {
            char next = sourceCode.charAt(currentPosition + 1);

            if ((current == '=' && next == '=') ||
                    (current == '!' && next == '=') ||
                    (current == '+' && (next == '=' || next == '+')) ||
                    (current == '-' && (next == '=' || next == '-')) ||
                    (current == '*' && next == '=') ||
                    (current == '/' && next == '=') ||
                    (current == '%' && next == '=') ||
                    (current == '>' && next == '=') ||
                    (current == '<' && next == '=') ||
                    (current == '&' && next == '&') ||
                    (current == '|' && next == '|')){
                String operator = sourceCode.substring(currentPosition, currentPosition+2);
                currentPosition+=2;
                return new Token(TokenType.OPERATOR, operator);
            }
        }
        currentPosition++;
        return new Token(TokenType.OPERATOR, String.valueOf(current));
    }
}