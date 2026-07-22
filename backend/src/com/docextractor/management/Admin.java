package com.docextractor.management;

import com.docextractor.management.log.AccessLog;
import com.docextractor.management.log.AppLog;
import com.docextractor.management.log.LogInitializer;
import com.docextractor.util.JsonResponse;
import com.docextractor.util.ServiceException;
import com.docextractor.util.StringUtils;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class Admin extends HttpServlet {

    private static final long serialVersionUID = 1L;

    public static final String VERSION = "v1.0.0";
    public static final String CONFIG_FILE_NAME = "config.env";
    public static final String CONTEXT_NAME = "DocExtractorFromWeb";

    private static String contextPath;
    private static String contextName;
    private static HashMap<String, SystemConfig> systemConfigMap;
    private static ConfigurationParser<SystemConfig> configurationParser;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        setContextName(CONTEXT_NAME);
        setContextPath(System.getProperty("user.dir") + File.separator + contextName);

        try {
            InitStructure.initAll(contextPath);
            LogInitializer.init(contextPath);
            AppLog.info("Admin starting");
            setConfigurationParser(
                    new ConfigurationParser<SystemConfig>(CONFIG_FILE_NAME, contextPath, SystemConfig.class));
            setSystemConfigMap(configurationParser.loadConfigFromFile());
            AppLog.info("Admin started. contextPath={}", contextPath);
            AppLog.debug("Loaded config sections={}", systemConfigMap.keySet());
        } catch (Exception e) {
            AppLog.error("Admin init failed", e);
            throw new ServletException("Admin init failed: " + e.getMessage(), e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doProcess(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doProcess(request, response);
    }

    private void doProcess(HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonResponse json = new JsonResponse(response);
        String func = request.getParameter("func");
        AccessLog.request("Admin", request.getMethod(), func, request.getRemoteAddr());
        try {
            if (StringUtils.isNullOrEmpty(func)) {
                throw new ServiceException(-9, "func is null.");
            }

            if ("getversion".equalsIgnoreCase(func)) {
                AppLog.debug("Admin getversion requested");
                json.sendOk(buildGetVersion("Admin"));
                return;
            }

            if ("getconfig".equalsIgnoreCase(func)) {
                AppLog.debug("Admin getconfig requested");
                json.sendOk(buildGetConfig());
                return;
            }

            if ("reloadConfig".equalsIgnoreCase(func)) {
                setSystemConfigMap(configurationParser.loadConfigFromFile());
                AppLog.info("Config reloaded. sections={}", systemConfigMap.keySet());
                Map<String, Object> body = new LinkedHashMap<String, Object>();
                body.put("code", Integer.valueOf(0));
                body.put("message", "config reloaded");
                body.put("sections", systemConfigMap.keySet());
                json.sendOk(body);
                return;
            }

            throw new ServiceException(-9, "unrecognized func " + func);
        } catch (ServiceException ex) {
            AppLog.error("Admin service error code={} message={}", Integer.valueOf(ex.getCode()), ex.getMessage());
            json.sendError(HttpServletResponse.SC_OK, ex.getCode(), ex.getMessage());
        } catch (Exception ex) {
            AppLog.error("Admin unexpected error", ex);
            json.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, -1, "internal error");
        }
    }

    public static Map<String, Object> buildGetVersion(String servletName) {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("code", Integer.valueOf(0));
        body.put("version", VERSION);
        body.put("servlet", servletName);
        body.put("contextName", contextName);
        body.put("contextPath", contextPath);
        return body;
    }

    public static Map<String, Object> buildGetConfig() {
        SystemConfig app = getAppConfig();
        Map<String, Object> safe = new LinkedHashMap<String, Object>();
        safe.put("source_provider", app.getSourceProvider());
        safe.put("storage_provider", app.getStorageProvider());
        safe.put("documents_root", app.getDocumentsRoot());
        safe.put("container_name", app.getContainerName());
        safe.put("http_connect_timeout", Long.valueOf(app.getHttpConnectTimeout()));
        safe.put("http_read_timeout", Long.valueOf(app.getHttpReadTimeout()));
        safe.put("max_file_size_bytes", Long.valueOf(app.getMaxFileSizeBytes()));
        safe.put("mock_enabled", Boolean.valueOf(app.isMockEnabled()));
        safe.put("zendesk_sell_base_url", app.getZendeskSellBaseUrl());
        safe.put("zendesk_sell_api_token_configured",
                Boolean.valueOf(!StringUtils.isNullOrEmpty(app.getZendeskSellApiToken())
                        && !"dummy-token".equals(app.getZendeskSellApiToken())));
        safe.put("default_resource_type", app.getDefaultResourceType());
        safe.put("default_resource_id", app.getDefaultResourceId());
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("code", Integer.valueOf(0));
        body.put("config", safe);
        return body;
    }

    public static SystemConfig getAppConfig() {
        if (systemConfigMap == null || !systemConfigMap.containsKey(ConfigurationParser.APP_CONFIG_KEY)) {
            return new SystemConfig();
        }
        return systemConfigMap.get(ConfigurationParser.APP_CONFIG_KEY);
    }

    public static HashMap<String, SystemConfig> getSystemConfigMap() {
        return systemConfigMap;
    }

    public static String getContextPathValue() {
        return contextPath;
    }

    public static String getContextNameValue() {
        return contextName;
    }

    private static void setContextPath(String value) {
        contextPath = value;
    }

    private static void setContextName(String value) {
        contextName = value;
    }

    private static void setSystemConfigMap(HashMap<String, SystemConfig> value) {
        systemConfigMap = value;
    }

    private static void setConfigurationParser(ConfigurationParser<SystemConfig> value) {
        configurationParser = value;
    }
}
