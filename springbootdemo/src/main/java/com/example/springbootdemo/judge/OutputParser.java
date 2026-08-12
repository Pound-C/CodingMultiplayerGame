package com.example.springbootdemo.judge;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Parses a judge sandbox's stdout: one {@code CASE|n|STATUS|ms|b64(actual)|b64(error)} line per
 * test case plus a trailing {@code SUMMARY|total|passed} line. Any other output (accidental
 * prints, stray logging) is ignored rather than treated as a parse error.
 */
public final class OutputParser {

    private OutputParser() {}

    public static JudgeRunOutput parse(String stdout) {
        List<CaseOutcome> cases = new ArrayList<>();
        int total = 0;
        int passed = 0;

        for (String line : stdout.split("\\R")) {
            if (line.startsWith("CASE|")) {
                String[] parts = line.split("\\|", -1);
                if (parts.length < 6) {
                    continue;
                }
                try {
                    cases.add(new CaseOutcome(
                            Integer.parseInt(parts[1]),
                            CaseStatus.valueOf(parts[2]),
                            Long.parseLong(parts[3]),
                            decode(parts[4]),
                            decode(parts[5])));
                } catch (IllegalArgumentException ignored) {
                    // malformed line from stray output; skip it
                }
            } else if (line.startsWith("SUMMARY|")) {
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 3) {
                    try {
                        total = Integer.parseInt(parts[1]);
                        passed = Integer.parseInt(parts[2]);
                    } catch (NumberFormatException ignored) {
                        // fall through with whatever we already parsed from CASE lines
                    }
                }
            }
        }

        if (total == 0 && !cases.isEmpty()) {
            total = cases.size();
            passed = (int) cases.stream().filter(c -> c.status() == CaseStatus.PASS).count();
        }
        return new JudgeRunOutput(total, passed, cases);
    }

    private static String decode(String base64) {
        if (base64.isEmpty()) {
            return "";
        }
        try {
            return new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return "";
        }
    }
}
