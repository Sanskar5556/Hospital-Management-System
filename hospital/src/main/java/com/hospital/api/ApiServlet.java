package com.hospital.api;

import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

abstract class ApiServlet extends HttpServlet {
    protected static final ObjectMapper JSON = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .build();

    protected <T> T read(HttpServletRequest request, Class<T> type) throws IOException {
        return JSON.readValue(request.getInputStream(), type);
    }

    protected void send(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        JSON.writeValue(response.getOutputStream(), body);
    }

    protected void message(HttpServletResponse response, int status, String message) throws IOException {
        send(response, status, java.util.Map.of("message", message));
    }

    protected int pathId(HttpServletRequest request) {
        String path = request.getPathInfo();
        if (path == null || !path.matches("/\\d+")) return -1;
        try {
            return Integer.parseInt(path.substring(1));
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    protected int queryId(HttpServletRequest request, String parameter) {
        try {
            return Integer.parseInt(request.getParameter(parameter));
        } catch (RuntimeException exception) {
            return -1;
        }
    }
}
