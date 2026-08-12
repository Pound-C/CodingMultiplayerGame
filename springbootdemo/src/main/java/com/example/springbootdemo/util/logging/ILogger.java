package com.example.springbootdemo.util.logging;

/** App-level logging abstraction so call sites depend on our own type, not SLF4J directly. */
public interface ILogger {

    void debug(String message);

    void debug(String format, Object... args);

    void info(String message);

    void info(String format, Object... args);

    void warn(String message);

    void warn(String format, Object... args);

    void error(String message);

    void error(String message, Throwable throwable);
}
