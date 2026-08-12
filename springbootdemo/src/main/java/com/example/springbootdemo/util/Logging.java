package com.example.springbootdemo.util;

/**
 * Call-site helpers for debug-level method tracing: {@code log.debug(Logging.logEnter());} as the
 * first line of a method and {@code log.debug(Logging.logExit());} before each return. Both
 * inspect the stack to name the calling class/method automatically, so call sites stay one-liners.
 */
public final class Logging {

    private Logging() {}

    public static String logEnter(Object... args) {
        return trace("ENTER", args);
    }

    public static String logExit(Object... result) {
        return trace("EXIT", result);
    }

    /**
     * Partially masks an identifier/PII value for debug logs (IDs, usernames, emails) — keeps the
     * first and last character so log lines stay correlatable without exposing the full value.
     */
    public static String mask(Object value) {
        if (value == null) {
            return "null";
        }
        String s = String.valueOf(value);
        if (s.length() <= 2) {
            return "*".repeat(s.length());
        }
        return s.charAt(0) + "*".repeat(s.length() - 2) + s.charAt(s.length() - 1);
    }

    private static String trace(String label, Object[] values) {
        StackTraceElement caller = Thread.currentThread().getStackTrace()[3];
        String location = caller.getClassName() + "." + caller.getMethodName() + "()";
        if (values == null || values.length == 0) {
            return label + " " + location;
        }
        StringBuilder sb = new StringBuilder(label).append(' ').append(location).append(" - ");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(values[i]);
        }
        return sb.toString();
    }
}
