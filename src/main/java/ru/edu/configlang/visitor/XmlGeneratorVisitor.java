package ru.edu.configlang.visitor;

import ru.edu.configlang.ConfigLangBaseVisitor;
import ru.edu.configlang.ConfigLangParser;
import ru.edu.configlang.exception.ConfigSyntaxException;

import java.util.HashMap;
import java.util.Map;

public class XmlGeneratorVisitor extends ConfigLangBaseVisitor<StringBuilder> {
    private final Map<String, String> constants = new HashMap<>();
    private final StringBuilder xmlOutput = new StringBuilder();

    @Override
    public StringBuilder visitProgram(ConfigLangParser.ProgramContext ctx) {
        xmlOutput.append("<config>\n");
        ctx.statement().forEach(this::visit);
        xmlOutput.append("</config>\n");
        return xmlOutput;
    }

    @Override
    public StringBuilder visitConstDecl(ConfigLangParser.ConstDeclContext ctx) {
        String name = ctx.IDENTIFIER().getText();
        String value = resolveValue(ctx.value());
        constants.put(name, value);
        return xmlOutput;
    }

    @Override
    public StringBuilder visitDict(ConfigLangParser.DictContext ctx) {
        return visitDict(ctx, "  ");
    }

    private StringBuilder visitDict(ConfigLangParser.DictContext ctx, String indent) {
        xmlOutput.append(indent).append("<dict>\n");
        for (ConfigLangParser.DictItemContext item : ctx.dictItem()) {
            visitDictItem(item, indent + "  ");
        }
        xmlOutput.append(indent).append("</dict>\n");
        return xmlOutput;
    }

    private void visitDictItem(ConfigLangParser.DictItemContext ctx, String indent) {
        String key = ctx.IDENTIFIER().getText();

        if (ctx.value().dict() != null) {
            xmlOutput.append(indent).append("<item name=\"").append(key).append("\">\n");
            visitDict(ctx.value().dict(), indent + "  ");
            xmlOutput.append(indent).append("</item>\n");
        } else {
            xmlOutput.append(indent).append("<item name=\"").append(key).append("\">");
            xmlOutput.append(resolveValue(ctx.value()));
            xmlOutput.append("</item>\n");
        }
    }

    private String resolveValue(ConfigLangParser.ValueContext ctx) {
        if (ctx.NUMBER() != null) {
            return ctx.NUMBER().getText();
        }
        if (ctx.CONST_REF() != null) {
            String constName = ctx.CONST_REF().getText().replace("$", "");
            if (!constants.containsKey(constName)) {
                throw new ConfigSyntaxException("Undefined constant: " + constName);
            }
            return constants.get(constName);
        }
        return "";
    }
}