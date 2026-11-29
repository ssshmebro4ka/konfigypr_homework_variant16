package ru.edu.configlang.visitor;

import ru.edu.configlang.ConfigLangBaseVisitor;
import ru.edu.configlang.ConfigLangParser;
import ru.edu.configlang.exception.ConfigSyntaxException;
import ru.edu.configlang.model.ConstValue;
import ru.edu.configlang.model.Value;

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
        xmlOutput.append("  <dict>\n");
        ctx.dictItem().forEach(item -> visitDictItem(item, "    "));
        xmlOutput.append("  </dict>\n");
        return xmlOutput;
    }

    private void visitDictItem(ConfigLangParser.DictItemContext ctx, String indent) {
        String key = ctx.IDENTIFIER().getText();
        xmlOutput.append(indent).append("<item name=\"").append(key).append("\">");

        if (ctx.value().dict() != null) {
            xmlOutput.append("\n");
            ctx.value().dict().dictItem().forEach(sub ->
                    visitDictItem(sub, indent + "  ")
            );
            xmlOutput.append(indent);
        } else {
            xmlOutput.append(resolveValue(ctx.value()));
        }
        xmlOutput.append("</item>\n");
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
        if (ctx.dict() != null) {
            return "nested_dict";
        }
        throw new ConfigSyntaxException("Unknown value type");
    }
}