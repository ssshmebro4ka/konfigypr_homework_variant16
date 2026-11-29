package ru.edu.configlang;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import ru.edu.configlang.exception.ConfigSyntaxException;
import ru.edu.configlang.visitor.XmlGeneratorVisitor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Error: Please provide a file path as an argument.");
            System.exit(1);
        }

        try {
            String content = Files.readString(Path.of(args[0]));
            String xmlResult = transpile(content);
            System.out.println(xmlResult);
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        } catch (ConfigSyntaxException e) {
            System.err.println("Syntax Error: " + e.getMessage());
        }
    }

    public static String transpile(String input) {
        ConfigLangLexer lexer = new ConfigLangLexer(CharStreams.fromString(input));
        ConfigLangParser parser = new ConfigLangParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();

        parser.addErrorListener(new org.antlr.v4.runtime.BaseErrorListener() {
            @Override
            public void syntaxError(org.antlr.v4.runtime.Recognizer<?, ?> recognizer,
                                    Object offendingSymbol, int line, int charPositionInLine,
                                    String msg, org.antlr.v4.runtime.RecognitionException e) {
                throw new ConfigSyntaxException("Line " + line + ":" + charPositionInLine + " " + msg);
            }
        });

        ParseTree tree = parser.program();
        XmlGeneratorVisitor visitor = new XmlGeneratorVisitor();
        return visitor.visit(tree).toString();
    }
}