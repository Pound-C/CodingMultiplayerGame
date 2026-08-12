package com.example.springbootdemo.util.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** SLF4J-backed {@link ILogger}. Usage: {@code private final ILogger logger = new LoggerWrapper(getClass());} */
public class LoggerWrapper implements ILogger {

    private final Logger delegate;

    public LoggerWrapper(Class<?> owner) {
        this.delegate = LoggerFactory.getLogger(owner);
    }

    @Override
    public void debug(String message) {
        delegate.debug(message);
    }

    @Override
    public void debug(String format, Object... args) {
        delegate.debug(format, args);
    }

    @Override
    public void info(String message) {
        delegate.info(message);
    }

    @Override
    public void info(String format, Object... args) {
        delegate.info(format, args);
    }

    @Override
    public void warn(String message) {
        delegate.warn(message);
    }

    @Override
    public void warn(String format, Object... args) {
        delegate.warn(format, args);
    }

    @Override
    public void error(String message) {
        delegate.error(message);
    }

    @Override
    public void error(String message, Throwable throwable) {
        delegate.error(message, throwable);
    }
}
