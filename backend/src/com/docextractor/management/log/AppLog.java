package com.docextractor.management.log;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class AppLog {

    private static final Logger LOG = LogManager.getLogger("APP");

    private AppLog() {
    }

    public static void debug(String message) {
        LOG.debug(message);
    }

    public static void debug(String message, Object... params) {
        LOG.debug(message, params);
    }

    public static void info(String message) {
        LOG.info(message);
    }

    public static void info(String message, Object... params) {
        LOG.info(message, params);
    }

    public static void error(String message) {
        LOG.error(message);
    }

    public static void error(String message, Throwable throwable) {
        LOG.error(message, throwable);
    }

    public static void error(String message, Object... params) {
        LOG.error(message, params);
    }
}
