package com.example.springbootdemo.judge;

import com.example.springbootdemo.domain.Problem;
import com.example.springbootdemo.domain.TestCase;
import com.example.springbootdemo.domain.enums.Language;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class JavaHarnessBuilder implements HarnessBuilder {

    @Override
    public Language language() {
        return Language.JAVA;
    }

    @Override
    public String fileName() {
        return "Main.java";
    }

    @Override
    public String build(Problem problem, String userSourceCode, List<TestCase> testCases) {
        List<ParamDef> params = HarnessSupport.parseParams(problem.getParamsJson());
        String returnType = problem.getReturnType();

        StringBuilder src = new StringBuilder();
        src.append("import java.util.Base64;\n\n");
        src.append(userSourceCode).append("\n\n");
        src.append("public class Main {\n");
        src.append("    public static void main(String[] args) {\n");
        src.append("        Solution solution = new Solution();\n");
        src.append("        int total = 0;\n");
        src.append("        int passed = 0;\n");

        for (int i = 0; i < testCases.size(); i++) {
            TestCase tc = testCases.get(i);
            JsonNode inputArgs = HarnessSupport.readTree(tc.getInput());
            JsonNode expected = HarnessSupport.readTree(tc.getExpectedOutput());

            StringBuilder argsList = new StringBuilder();
            for (int a = 0; a < params.size(); a++) {
                if (a > 0) {
                    argsList.append(", ");
                }
                argsList.append(LiteralRenderer.render(Language.JAVA, inputArgs.get(a), params.get(a).type()));
            }
            String expectedLiteral = LiteralRenderer.render(Language.JAVA, expected, returnType);

            src.append("        total++;\n");
            src.append("        {\n");
            src.append("            try {\n");
            src.append("                long start = System.nanoTime();\n");
            src.append("                ")
                    .append(javaTypeName(returnType))
                    .append(" actual = solution.")
                    .append(problem.getFunctionName())
                    .append("(")
                    .append(argsList)
                    .append(");\n");
            src.append("                long ms = (System.nanoTime() - start) / 1000000;\n");
            src.append("                boolean ok = ")
                    .append(compareExpr(returnType, "actual", expectedLiteral))
                    .append(";\n");
            src.append("                if (ok) passed++;\n");
            src.append("                System.out.println(\"CASE|" + (i + 1) + "|\" + (ok ? \"PASS\" : \"FAIL\") + \"|\" + ms + \"|\" + b64(")
                    .append(toStringExpr(returnType, "actual"))
                    .append(") + \"|\");\n");
            src.append("            } catch (Throwable t) {\n");
            src.append("                System.out.println(\"CASE|" + (i + 1) + "|ERROR|0|\" + b64(\"\") + \"|\" + b64(String.valueOf(t)));\n");
            src.append("            }\n");
            src.append("        }\n");
        }

        src.append("        System.out.println(\"SUMMARY|\" + total + \"|\" + passed);\n");
        src.append("    }\n\n");
        src.append("    static String b64(String s) {\n");
        src.append(
                "        return Base64.getEncoder().encodeToString(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));\n");
        src.append("    }\n");
        src.append("}\n");
        return src.toString();
    }

    private static String javaTypeName(String type) {
        return switch (type) {
            case "int" -> "int";
            case "boolean" -> "boolean";
            case "string" -> "String";
            case "int[]" -> "int[]";
            default -> throw new IllegalArgumentException("Unsupported return type: " + type);
        };
    }

    private static String compareExpr(String type, String actualVar, String expectedLiteral) {
        return switch (type) {
            case "int", "boolean" -> actualVar + " == " + expectedLiteral;
            case "string" -> "java.util.Objects.equals(" + actualVar + ", " + expectedLiteral + ")";
            case "int[]" -> "java.util.Arrays.equals(" + actualVar + ", " + expectedLiteral + ")";
            default -> throw new IllegalArgumentException("Unsupported return type: " + type);
        };
    }

    private static String toStringExpr(String type, String actualVar) {
        return "int[]".equals(type)
                ? "java.util.Arrays.toString(" + actualVar + ")"
                : "String.valueOf(" + actualVar + ")";
    }
}
