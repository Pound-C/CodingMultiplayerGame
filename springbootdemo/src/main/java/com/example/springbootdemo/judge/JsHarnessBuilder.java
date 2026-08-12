package com.example.springbootdemo.judge;

import com.example.springbootdemo.domain.Problem;
import com.example.springbootdemo.domain.TestCase;
import com.example.springbootdemo.domain.enums.Language;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class JsHarnessBuilder implements HarnessBuilder {

    @Override
    public Language language() {
        return Language.JAVASCRIPT;
    }

    @Override
    public String fileName() {
        return "main.js";
    }

    @Override
    public String build(Problem problem, String userSourceCode, List<TestCase> testCases) {
        List<ParamDef> params = HarnessSupport.parseParams(problem.getParamsJson());
        String returnType = problem.getReturnType();

        StringBuilder src = new StringBuilder();
        src.append(userSourceCode).append("\n\n");
        src.append("function _b64(s) {\n");
        src.append("  return Buffer.from(String(s), 'utf-8').toString('base64');\n");
        src.append("}\n\n");
        src.append("function _run() {\n");
        src.append("  let total = 0;\n");
        src.append("  let passed = 0;\n");

        for (int i = 0; i < testCases.size(); i++) {
            TestCase tc = testCases.get(i);
            JsonNode inputArgs = HarnessSupport.readTree(tc.getInput());
            JsonNode expected = HarnessSupport.readTree(tc.getExpectedOutput());

            StringBuilder argsList = new StringBuilder();
            for (int a = 0; a < params.size(); a++) {
                if (a > 0) {
                    argsList.append(", ");
                }
                argsList.append(
                        LiteralRenderer.render(Language.JAVASCRIPT, inputArgs.get(a), params.get(a).type()));
            }
            String expectedLiteral = LiteralRenderer.render(Language.JAVASCRIPT, expected, returnType);
            int caseNum = i + 1;

            src.append("  total++;\n");
            src.append("  {\n");
            src.append("    try {\n");
            src.append("      const __start = Date.now();\n");
            src.append("      const actual = ")
                    .append(problem.getFunctionName())
                    .append("(")
                    .append(argsList)
                    .append(");\n");
            src.append("      const ms = Date.now() - __start;\n");
            src.append("      const expected = ").append(expectedLiteral).append(";\n");
            src.append("      const ok = JSON.stringify(actual) === JSON.stringify(expected);\n");
            src.append("      if (ok) passed++;\n");
            src.append("      console.log(\"CASE|")
                    .append(caseNum)
                    .append("|\" + (ok ? \"PASS\" : \"FAIL\") + \"|\" + ms + \"|\" + _b64(JSON.stringify(actual)) + \"|\");\n");
            src.append("    } catch (__e) {\n");
            src.append("      console.log(\"CASE|")
                    .append(caseNum)
                    .append("|ERROR|0|\" + _b64(\"\") + \"|\" + _b64((__e && __e.stack) || __e));\n");
            src.append("    }\n");
            src.append("  }\n");
        }

        src.append("  console.log(\"SUMMARY|\" + total + \"|\" + passed);\n");
        src.append("}\n\n");
        src.append("_run();\n");
        return src.toString();
    }
}
