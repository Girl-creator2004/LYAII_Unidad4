package com.dixiesystems.compiladorfinal.compiler;

import java.util.ArrayList;
import java.util.List;

/**
 * Compilador muy simple para expresiones aritméticas con +, -, *, / y paréntesis.
 * Genera:
 *  - IR de tres direcciones
 *  - IR optimizado con constant folding
 *  - Código objeto para una máquina virtual ficticia
 */
public class ArithmeticCompiler {

    /* ===== Resultados expuestos al exterior ===== */

    public static class CompileResult {
        public final List<IRInstruction> ir;
        public final List<IRInstruction> optimized;
        public final List<String> objectCode;

        public CompileResult(List<IRInstruction> ir,
                             List<IRInstruction> optimized,
                             List<String> objectCode) {
            this.ir = ir;
            this.optimized = optimized;
            this.objectCode = objectCode;
        }
    }

    /**
     * Instrucción de IR de tres direcciones.
     */
    public static class IRInstruction {
        public final String op;
        public final String arg1;
        public final String arg2;
        public final String result;

        public IRInstruction(String op, String arg1, String arg2, String result) {
            this.op = op;
            this.arg1 = arg1;
            this.arg2 = arg2;
            this.result = result;
        }

        @Override
        public String toString() {
            if ("PRINT".equals(op)) {
                return "PRINT " + arg1;
            } else if ("MOV".equals(op)) {
                return "MOV " + result + ", " + arg1;
            } else {
                return op + " " + arg1 + ", " + arg2 + " -> " + result;
            }
        }
    }

    /* ===== Tokens y Lexer ===== */

    private enum TokenType {
        NUMBER,
        PLUS, MINUS, STAR, SLASH,
        LPAREN, RPAREN,
        EOF
    }

    private static class Token {
        final TokenType type;
        final String lexeme;

        Token(TokenType type, String lexeme) {
            this.type = type;
            this.lexeme = lexeme;
        }

        @Override
        public String toString() {
            return type + "('" + lexeme + "')";
        }
    }

    private static class Lexer {
        private final String src;
        private int pos = 0;

        Lexer(String src) {
            this.src = src;
        }

        private boolean isAtEnd() {
            return pos >= src.length();
        }

        private char peek() {
            if (isAtEnd()) return '\0';
            return src.charAt(pos);
        }

        private char advance() {
            char c = peek();
            pos++;
            return c;
        }

        private void skipWhitespace() {
            while (!isAtEnd()) {
                char c = peek();
                if (Character.isWhitespace(c)) {
                    advance();
                } else {
                    break;
                }
            }
        }

        Token nextToken() {
            skipWhitespace();

            if (isAtEnd()) {
                return new Token(TokenType.EOF, "");
            }

            char c = advance();

            if (Character.isDigit(c)) {
                StringBuilder sb = new StringBuilder();
                sb.append(c);
                while (!isAtEnd() && Character.isDigit(peek())) {
                    sb.append(advance());
                }
                return new Token(TokenType.NUMBER, sb.toString());
            }

            switch (c) {
                case '+': return new Token(TokenType.PLUS, "+");
                case '-': return new Token(TokenType.MINUS, "-");
                case '*': return new Token(TokenType.STAR, "*");
                case '/': return new Token(TokenType.SLASH, "/");
                case '(': return new Token(TokenType.LPAREN, "(");
                case ')': return new Token(TokenType.RPAREN, ")");
            }

            throw new RuntimeException("Carácter no válido en expresión: '" + c + "'");
        }

        static List<Token> tokenize(String src) {
            Lexer lex = new Lexer(src);
            List<Token> tokens = new ArrayList<>();
            Token t;
            do {
                t = lex.nextToken();
                tokens.add(t);
            } while (t.type != TokenType.EOF);
            return tokens;
        }
    }

    /* ===== AST ===== */

    private static abstract class ExprNode {}

    private static class NumberNode extends ExprNode {
        final int value;
        NumberNode(int value) { this.value = value; }
    }

    private static class BinaryNode extends ExprNode {
        final ExprNode left;
        final Token operator;
        final ExprNode right;

        BinaryNode(ExprNode left, Token operator, ExprNode right) {
            this.left = left;
            this.operator = operator;
            this.right = right;
        }
    }

    /* ===== Parser ===== */

    private static class Parser {
        private final List<Token> tokens;
        private int current = 0;

        Parser(List<Token> tokens) {
            this.tokens = tokens;
        }

        ExprNode parse() {
            ExprNode expr = expression();
            if (!isAtEnd()) {
                throw new RuntimeException("Token inesperado: " + peek().lexeme);
            }
            return expr;
        }

        private boolean isAtEnd() {
            return peek().type == TokenType.EOF;
        }

        private Token peek() {
            return tokens.get(current);
        }

        private Token previous() {
            return tokens.get(current - 1);
        }

        private Token advance() {
            if (!isAtEnd()) current++;
            return previous();
        }

        private boolean check(TokenType type) {
            if (isAtEnd()) return false;
            return peek().type == type;
        }

        private boolean match(TokenType... types) {
            for (TokenType t : types) {
                if (check(t)) {
                    advance();
                    return true;
                }
            }
            return false;
        }

        private Token consume(TokenType type, String message) {
            if (check(type)) return advance();
            throw new RuntimeException(message + " Encontrado: '" + peek().lexeme + "'");
        }

        private ExprNode expression() {
            ExprNode expr = term();
            while (match(TokenType.PLUS, TokenType.MINUS)) {
                Token op = previous();
                ExprNode right = term();
                expr = new BinaryNode(expr, op, right);
            }
            return expr;
        }

        private ExprNode term() {
            ExprNode expr = factor();
            while (match(TokenType.STAR, TokenType.SLASH)) {
                Token op = previous();
                ExprNode right = factor();
                expr = new BinaryNode(expr, op, right);
            }
            return expr;
        }

        private ExprNode factor() {
            if (match(TokenType.NUMBER)) {
                int value = Integer.parseInt(previous().lexeme);
                return new NumberNode(value);
            }
            if (match(TokenType.LPAREN)) {
                ExprNode expr = expression();
                consume(TokenType.RPAREN, "Se esperaba ')'");
                return expr;
            }
            throw new RuntimeException("Expresión inesperada: '" + peek().lexeme + "'");
        }
    }

    /* ===== Generación de IR ===== */

    private static class IRGenerator {
        private int tempCount = 0;

        String newTemp() {
            return "t" + (tempCount++);
        }

        String genExpr(ExprNode node, List<IRInstruction> code) {
            if (node instanceof NumberNode) {
                return "#" + ((NumberNode) node).value;
            } else if (node instanceof BinaryNode) {
                BinaryNode b = (BinaryNode) node;
                String left = genExpr(b.left, code);
                String right = genExpr(b.right, code);
                String temp = newTemp();
                String op;
                switch (b.operator.type) {
                    case PLUS:  op = "ADD"; break;
                    case MINUS: op = "SUB"; break;
                    case STAR:  op = "MUL"; break;
                    case SLASH: op = "DIV"; break;
                    default:
                        throw new RuntimeException("Operador no soportado en IR.");
                }
                code.add(new IRInstruction(op, left, right, temp));
                return temp;
            }
            throw new RuntimeException("Nodo de expresión no soportado.");
        }
    }

    /* ===== Optimizador (constant folding) ===== */

    private static class Optimizer {

        List<IRInstruction> optimize(List<IRInstruction> code) {
            List<IRInstruction> result = new ArrayList<>();
            for (IRInstruction inst : code) {
                if (isArithmetic(inst.op)
                        && inst.arg1 != null && inst.arg2 != null
                        && inst.arg1.startsWith("#") && inst.arg2.startsWith("#")) {

                    int a = Integer.parseInt(inst.arg1.substring(1));
                    int b = Integer.parseInt(inst.arg2.substring(1));
                    int c;
                    switch (inst.op) {
                        case "ADD": c = a + b; break;
                        case "SUB": c = a - b; break;
                        case "MUL": c = a * b; break;
                        case "DIV":
                            if (b == 0) {
                                throw new RuntimeException("División entre cero en constante.");
                            }
                            c = a / b;
                            break;
                        default:
                            throw new RuntimeException("Operación aritmética desconocida en optimizador.");
                    }
                    result.add(new IRInstruction("MOV", "#" + c, null, inst.result));
                } else {
                    result.add(inst);
                }
            }
            return result;
        }

        private boolean isArithmetic(String op) {
            return "ADD".equals(op) || "SUB".equals(op)
                    || "MUL".equals(op) || "DIV".equals(op);
        }
    }

    /* ===== Generación de código objeto ===== */

    private static class ObjectCodeGenerator {
        List<String> generate(List<IRInstruction> code) {
            List<String> lines = new ArrayList<>();
            int addr = 0;
            for (IRInstruction inst : code) {
                String asm;
                switch (inst.op) {
                    case "MOV":
                        asm = "MOV " + inst.result + ", " + inst.arg1;
                        break;
                    case "PRINT":
                        asm = "PRINT " + inst.arg1;
                        break;
                    case "ADD":
                    case "SUB":
                    case "MUL":
                    case "DIV":
                        asm = inst.op + " " + inst.result + ", " + inst.arg1 + ", " + inst.arg2;
                        break;
                    default:
                        throw new RuntimeException("Operación desconocida en código objeto: " + inst.op);
                }
                lines.add(String.format("%04d: %s", addr++, asm));
            }
            return lines;
        }
    }

    /* ===== Punto de entrada del compilador aritmético ===== */

    /**
     * Compila una expresión aritmética:
     *  - Tokeniza
     *  - Parsea
     *  - Genera IR
     *  - Optimiza IR
     *  - Genera código objeto
     */
    public static CompileResult compile(String exprSource) {
        // 1. Léxico
        List<Token> tokens = Lexer.tokenize(exprSource);

        // 2. Sintáctico
        Parser parser = new Parser(tokens);
        ExprNode ast = parser.parse();

        // 3. IR
        IRGenerator irGen = new IRGenerator();
        List<IRInstruction> ir = new ArrayList<>();
        String finalTemp = irGen.genExpr(ast, ir);

        // Añadimos un PRINT del resultado final
        ir.add(new IRInstruction("PRINT", finalTemp, null, null));

        // 4. Optimización
        Optimizer opt = new Optimizer();
        List<IRInstruction> optimized = opt.optimize(ir);

        // 5. Código objeto
        ObjectCodeGenerator ocg = new ObjectCodeGenerator();
        List<String> object = ocg.generate(optimized);

        return new CompileResult(ir, optimized, object);
    }
}
