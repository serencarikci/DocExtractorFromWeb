package com.docextractor.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.http.HttpServletResponse;

public class JsonResponse {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private final HttpServletResponse response;

    public JsonResponse(HttpServletResponse response) {
        this.response = response;
    }

    public void sendOk(Object body) throws IOException {
        send(HttpServletResponse.SC_OK, body);
    }

    public void sendError(int httpStatus, int code, String message) throws IOException {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("code", Integer.valueOf(code));
        body.put("message", message);
        send(httpStatus, body);
    }

    public void send(int httpStatus, Object body) throws IOException {
        response.setStatus(httpStatus);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = response.getWriter();
        writer.write(GSON.toJson(body));
        writer.flush();
    }
}
