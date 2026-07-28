package com.docextractor.management.log;

import java.io.File;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LoggerContext;

public final class LogInitializer {

    public static final String LOG_DIR_PROPERTY = "doc.extractor.log.dir";

    private LogInitializer() {
    }

    public static void init(String contextPath) {
        File logDir = new File(contextPath, "Log");
        if (!logDir.exists()) {
            logDir.mkdirs();
        }
        System.setProperty(LOG_DIR_PROPERTY, logDir.getAbsolutePath());

        LoggerContext context = (LoggerContext) LogManager.getContext(false);
        context.reconfigure();

        AppLog.info("Log4j2 initialized. logDir={}", logDir.getAbsolutePath());
        AppLog.debug("APP logger debug level is enabled");
    }
}
