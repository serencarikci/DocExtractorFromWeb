package com.docextractor.extractor;

import com.docextractor.extractor.services.Services;
import com.docextractor.management.Admin;
import com.docextractor.management.log.AccessLog;
import com.docextractor.management.log.AppLog;
import com.docextractor.util.JsonResponse;
import com.docextractor.util.ServiceException;
import com.docextractor.util.StringUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class Extractor extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    public void init() throws ServletException {
        super.init();
        AppLog.info("Extractor started");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handle(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handle(request, response);
    }

    private void handle(HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonResponse json = new JsonResponse(response);
        String func = request.getParameter("func");
        AccessLog.request("Extractor", request.getMethod(), func, request.getRemoteAddr());
        try {
            if (StringUtils.isNullOrEmpty(func)) {
                throw new ServiceException(-9, "func is null.");
            }

            if ("getversion".equalsIgnoreCase(func)) {
                AppLog.debug("Extractor getversion requested");
                json.sendOk(Admin.buildGetVersion("Extractor"));
                return;
            }

            if ("getconfig".equalsIgnoreCase(func)) {
                AppLog.debug("Extractor getconfig requested");
                json.sendOk(Admin.buildGetConfig());
                return;
            }

            Map<String, String> params = readParams(request);
            String body = readBody(request);
            Services.doProcess(params, body, json);
        } catch (ServiceException ex) {
            AppLog.error("Extractor service error code={} message={}", Integer.valueOf(ex.getCode()), ex.getMessage());
            json.sendError(HttpServletResponse.SC_OK, ex.getCode(), ex.getMessage());
        } catch (Exception ex) {
            AppLog.error("Extractor unexpected error", ex);
            json.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, -1, "internal error");
        }
    }

    private Map<String, String> readParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<String, String>();
        Enumeration<?> names = request.getParameterNames();
        while (names.hasMoreElements()) {
            String name = String.valueOf(names.nextElement());
            params.put(name, request.getParameter(name));
        }
        return params;
    }

    private String readBody(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }
}
