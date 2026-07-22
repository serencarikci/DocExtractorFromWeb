package com.docextractor.extractor.services;

import com.docextractor.management.Admin;
import com.docextractor.management.SystemConfig;
import com.docextractor.management.log.AppLog;
import com.docextractor.model.Doc;
import com.docextractor.util.JsonResponse;
import com.docextractor.util.ServiceException;
import com.docextractor.util.StringUtils;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Services {

    private Services() {
    }

    public static void doProcess(Map<String, String> params, String body, JsonResponse response) throws Exception {
        String func = params.get("func");
        if (StringUtils.isNullOrEmpty(func)) {
            throw new ServiceException(-9, "func is null.");
        }

        SystemConfig config = Admin.getAppConfig();
        if (config.isLogRequest()) {
            AppLog.info("Extractor func={} params={}", func, sanitizeParams(params));
        } else {
            AppLog.debug("Extractor func={}", func);
        }

        if ("extract".equalsIgnoreCase(func)) {
            String resourceType = StringUtils.defaultIfEmpty(params.get("resource_type"),
                    config.getDefaultResourceType());
            String resourceId = StringUtils.defaultIfEmpty(params.get("resource_id"), config.getDefaultResourceId());
            String targetFolder = StringUtils.defaultIfEmpty(params.get("target_folder"),
                    config.getDefaultTargetFolder());

            AppLog.info("Starting extract resourceType={} resourceId={} targetFolder={}", resourceType, resourceId,
                    targetFolder);
            DocumentExtractService extractService = new DocumentExtractService(config);
            List<Doc> docs = extractService.extract(resourceType, resourceId, targetFolder);
            AppLog.info("Extract finished total={}", Integer.valueOf(docs.size()));

            Map<String, Object> result = new LinkedHashMap<String, Object>();
            result.put("code", Integer.valueOf(0));
            result.put("resource_type", resourceType);
            result.put("resource_id", resourceId);
            result.put("target_folder", targetFolder);
            result.put("total", Integer.valueOf(docs.size()));
            result.put("documents", docs);
            response.sendOk(result);
            return;
        }

        if ("listLocal".equalsIgnoreCase(func)) {
            DocumentExtractService extractService = new DocumentExtractService(config);
            List<String> files = extractService.listLocalFiles();
            AppLog.debug("listLocal returned {} files", Integer.valueOf(files.size()));
            Map<String, Object> result = new LinkedHashMap<String, Object>();
            result.put("code", Integer.valueOf(0));
            result.put("files", files);
            response.sendOk(result);
            return;
        }

        throw new ServiceException(-9, "unrecognized func " + func);
    }

    private static Map<String, String> sanitizeParams(Map<String, String> params) {
        Map<String, String> copy = new LinkedHashMap<String, String>(params);
        if (copy.containsKey("api_token")) {
            copy.put("api_token", "***");
        }
        return copy;
    }
}
