package com.docextractor.management;

import com.docextractor.util.Handler;
import java.io.File;

public final class InitStructure {

    private InitStructure() {
    }

    public static void initAll(String contextPath) throws Exception {
        File root = ensureDir(new File(contextPath), "Unable to create context path: " + contextPath);
        ensureDir(new File(root, "Documents"), "Unable to create Documents directory");
        File logDir = ensureDir(new File(root, "Log"), "Unable to create Log directory");

        Handler handler = new Handler();
        File configTarget = new File(root, "config.env");
        if (!configTarget.exists()) {
            handler.copyClasspathResource("config.env.example", configTarget);
        }

        File log4jTarget = new File(logDir, "log4j2.xml");
        if (!log4jTarget.exists()) {
            handler.copyClasspathResource("log4j2.xml", log4jTarget);
        }
    }

    private static File ensureDir(File dir, String errorMessage) throws Exception {
        if (!dir.exists() && !dir.mkdirs()) {
            throw new Exception(errorMessage);
        }
        return dir;
    }
}
