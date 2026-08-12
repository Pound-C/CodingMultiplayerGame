package com.example.springbootdemo.judge;

import com.example.springbootdemo.domain.Problem;
import com.example.springbootdemo.domain.TestCase;
import com.example.springbootdemo.domain.enums.Language;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PythonHarnessBuilder implements HarnessBuilder {

    @Override
    public Language language() {
        return Language.PYTHON;
    }

    @Override
    public String fileName() {
        return "main.py";
    }

    @Override
    public String build(Problem problem, String userSourceCode, List<TestCase> testCases) {
        List<ParamDef> params = HarnessSupport.parseParams(problem.getParamsJson());
        String returnType = problem.getReturnType();

        StringBuilder src = new StringBuilder();
        src.append("import base64, time\n\n");
        src.append(userSourceCode).append("\n\n");
        src.append("def _b64(s):\n");
        src.append("    return base64.b64encode(str(s).encode(\"utf-8\")).decode(\"ascii\")\n\n");
        src.append("def _run():\n");
        src.append("    solution = Solution()\n");
        src.append("    total = 0\n");
        src.append("    passed = 0\n");

        for (int i = 0; i < testCases.size(); i++) {
            TestCase tc = testCases.get(i);
            JsonNode inputArgs = HarnessSupport.readTree(tc.getInput());
            JsonNode expected = HarnessSupport.readTree(tc.getExpectedOutput());

            StringBuilder argsList = new StringBuilder();
            for (int a = 0; a < params.size(); a++) {
                if (a > 0) {
                    argsList.append(", ");
                }
                argsList.append(LiteralRenderer.render(Language.PYTHON, inputArgs.get(a), params.get(a).type()));
            }
            String expectedLiteral = LiteralRenderer.render(Language.PYTHON, expected, returnType);
            int caseNum = i + 1;

            src.append("    total += 1\n");
            src.append("    try:\n");
            src.append("        __start = time.time()\n");
            src.append("        actual = solution.")
                    .append(problem.getFunctionName())
                    .append("(")
                    .append(argsList)
                    .append(")\n");
            src.append("        ms = int((time.time() - __start) * 1000)\n");
            src.append("        expected = ").append(expectedLiteral).append("\n");
            src.append("        ok = actual == expected\n");
            src.append("        if ok:\n");
            src.append("            passed += 1\n");
            src.append("        print(\"CASE|")
                    .append(caseNum)
                    .append("|\" + (\"PASS\" if ok else \"FAIL\") + \"|\" + str(ms) + \"|\" + _b64(actual) + \"|\")\n");
            src.append("    except Exception as __e:\n");
            src.append("        print(\"CASE|")
                    .append(caseNum)
                    .append("|ERROR|0|\" + _b64(\"\") + \"|\" + _b64(__e))\n");
        }

        src.append("    print(\"SUMMARY|\" + str(total) + \"|\" + str(passed))\n\n");
        src.append("_run()\n");
        return src.toString();
    }
}
