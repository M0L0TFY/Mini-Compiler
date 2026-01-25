import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class Parser {
    //CFG:-
//    Start -> Statement Start | Epsilon
//    Statement -> if ( Condition ) { Body } ElsePart| Declaration
    //ElsePart → else { Body } | Epsilon
///////   Declaration -> Declarator Identifier; | Declarator Identifier Operator Term; LEFT FACTORING
//    Declaration -> Declarator Identifier Declaration2
//    Declaration2 -> ; | Operator Term Declaration2Tail;
//    Declaration2Tail -> Operator Term | Epsilon
//    Declarator -> int | float | double
//    Condition -> Term Operator Term
    /////////   Body -> Identifier Operator; | Identifier Operator Term; | Declaration LEFT FACTORING
//    Body -> Identifier Body2 Body | Declaration Body | Epsilon
//    Body2 -> Operator; | Operator Term Declaration2Tail;
//    Term -> Identifier | Literal
    private final List<Token> tokenList;
    private final Stack<ASTNode> stack; //LL Parser
    private int currentToken = 0;

    public Parser(List<Token> tokenList) {
        this.tokenList = tokenList;
        this.stack = new Stack<>();
    }

    public ASTNode parse(){
        ASTNode root = new ASTNode("Start");
        ASTNode end = new ASTNode("$");
        stack.push(end);
        stack.push(root); //Start symbol

        while(!stack.isEmpty()){
            ASTNode parent = stack.peek();
            String top = parent.name;

            Token token = (currentToken < tokenList.size()) ? tokenList.get(currentToken) : null;
            String currentInput = (token != null) ? token.value : "$";
            TokenType currentType = (token != null) ? token.type : null;

            if (top.equals("$") && currentInput.equals("$")){
                System.out.println("Accepted/Legal Syntax");
                return root;
            }
            if (top.equals(currentInput) || match(top, currentType)){
                parent.value = currentInput;
                System.out.println("Match");
                stack.pop();
                currentToken++;
            }
            else {
                String[] newStackInput = predict(top, currentInput, currentType);
                System.out.println("Predict " +top);
                stack.pop();
                List<ASTNode> LLStack = new ArrayList<>();
                for (String symbol : newStackInput){
                    ASTNode child = new ASTNode(symbol);
                    if (!symbol.equals("(") && !symbol.equals(")") && !symbol.equals("{") && !symbol.equals("}")
                            && !symbol.equals(";") && !symbol.equals("if")){
                        parent.addChild(child);
                    }
                    LLStack.add(child);
                }

                for (int i = LLStack.size() - 1; i >= 0; i--) {
                    stack.push(LLStack.get(i));
                }
            }
        }
        return root;
    }

    private boolean match(String top, TokenType type) {
        if (top.equals("Identifier") && type == TokenType.IDENTIFIER)
            return true;
        if (top.equals("Literal") && type == TokenType.LITERAL)
            return true;
        else return false;
    }

    private String[] predict(String top, String currentInput, TokenType type){
        if (top.equals("Start") && (type == TokenType.DECLARATOR || type == TokenType.KEYWORD))
            return new String[]{"Statement", "Start"};
        if (top.equals("Start") && currentInput.equals("$"))
            return new String[]{};
        if (top.equals("Statement") && currentInput.equals("if"))
            return new String[]{"if", "(", "Condition", ")", "{", "Body", "}", "ElsePart"};
        if (top.equals("ElsePart") && currentInput.equals("else"))
            return new String[]{"else", "{", "Body", "}"};
        if (top.equals("ElsePart"))
            return new String[]{};
        if (top.equals("Statement") && (currentInput.equals("int") || currentInput.equals("float") || currentInput.equals("double")))
            return new String[]{"Declaration"};
        if (top.equals("Declaration"))
            return new String[]{"Declarator", "Identifier", "Declaration2"};
        if (top.equals("Declarator"))
            return new String[]{currentInput};
        if (top.equals("Declaration2") && currentInput.equals(";"))
            return new String[]{";"};
        if (top.equals("Declaration2") && type == TokenType.OPERATOR)
            return new String[]{"Operator", "Term", "Declaration2Tail", ";"};
        if (top.equals("Declaration2Tail") && (currentInput.equals("+") || currentInput.equals("-") || currentInput.equals("*") || currentInput.equals("/")))
            return new String[]{"Operator", "Term"};
        if (top.equals("Declaration2Tail") && currentInput.equals(";"))
            return new String[]{};
        if (top.equals("Condition") && (type == TokenType.IDENTIFIER || type == TokenType.LITERAL))
            return new String[]{"Term", "Operator", "Term"};
        if (top.equals("Body") && type == TokenType.IDENTIFIER)
            return new String[]{"Identifier", "Body2", "Body"};
        if (top.equals("Body") && type == TokenType.DECLARATOR)
            return new String[]{"Declaration", "Body"};
        if (top.equals("Body2") && (currentInput.equals("++") || currentInput.equals("--")))
            return new String[]{"Operator", ";"};
        if (top.equals("Body2") && type == TokenType.OPERATOR)
            return new String[]{"Operator", "Term", "Declaration2Tail", ";"};
        if (top.equals("Term") && type == TokenType.IDENTIFIER)
            return new String[]{"Identifier"};
        if (top.equals("Term") && type == TokenType.LITERAL)
            return new String[]{"Literal"};
        if (top.equals("Operator") && type == TokenType.OPERATOR)
            return new String[]{currentInput};
        if (top.equals("Body") && currentInput.equals("}"))
            return new String[]{};
        else throw new RuntimeException("Syntax Error");
    }
}