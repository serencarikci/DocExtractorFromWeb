package com.docextractor.management;

import com.docextractor.util.Handler;
import java.io.File;

public final class InitStructure {

    private InitStructure() {
    }

    public static void initAll(String contextPath) throws Exception {
        File root = new File(contextPath);
        if (!root.exists() && !root.mkdirs()) {
            throw new Exception("Unable to create context path: " + contextPath);
        }

        File documents = new File(root, "Documents");
        if (!documents.exists() && !documents.mkdirs()) {
            throw new Exception("Unable to create Documents directory");
        }

        File logDir = new File(root, "Log");
        if (!logDir.exists() && !logDir.mkdirs()) {
            throw new Exception("Unable to create Log directory");
        }

        Handler handler = new Handler();
        File configTarget = new File(root, "config.env");
        if (!configTarget.exists()) {
            handler.copyClasspathResource("config.env", configTarget);
        }

        File log4jTarget = new File(logDir, "log4j2.xml");
        if (!log4jTarget.exists()) {
            handler.copyClasspathResource("log4j2.xml", log4jTarget);
        }
    }
}
