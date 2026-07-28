package com.docextractor.management.log;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class AccessLog {

    private static final Logger LOG = LogManager.getLogger("ACCESS");

    private AccessLog() {
    }

    public static void request(String servlet, String method, String func, String remoteAddr) {
        LOG.info("servlet={} method={} func={} remoteAddr={}", servlet, method, func, remoteAddr);
    }
}
