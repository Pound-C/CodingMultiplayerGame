package com.example.springbootdemo.judge;

import com.example.springbootdemo.domain.enums.Language;
import com.fasterxml.jackson.databind.JsonNode;

/**
 * Renders a JSON test-case value as a source-code literal in the target language, given our
 * small type system (int, boolean, string, int[], string[]). Used to generate judge harnesses
 * with test data baked in directly, instead of parsing JSON at runtime inside the sandbox.
 */
final class LiteralRenderer {

    private LiteralRenderer() {}

    static String render(Language language, JsonNode value, String type) {
        return switch (type) {
            case "int" -> String.valueOf(value.asInt());
            case "boolean" -> renderBoolean(language, value.asBoolean());
            case "string" -> quote(value.asText());
            case "int[]" -> renderArray(language, value, node -> String.valueOf(node.asInt()), "int");
            case "string[]" -> renderArray(language, value, node -> quote(node.asText()), "String");
            default -> throw new IllegalArgumentException("Unsupported type: " + type);
        };
    }

    private static String renderBoolean(Language language, boolean value) {
        if (language == Language.PYTHON) {
            return value ? "True" : "False";
        }
        return String.valueOf(value);
    }

    private static String quote(String s) {
        String escaped =
                s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
        return "\"" + escaped + "\"";
    }

    private interface ElementRenderer {
        String render(JsonNode node);
    }

    private static String renderArray(
            Language language, JsonNode array, ElementRenderer element, String javaElementType) {
        StringBuilder sb = new StringBuilder();
        sb.append(language == Language.JAVA ? "new " + javaElementType + "[]{" : "[");
        for (int i = 0; i < array.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(element.render(array.get(i)));
        }
        sb.append(language == Language.JAVA ? "}" : "]");
        return sb.toString();
    }
}
