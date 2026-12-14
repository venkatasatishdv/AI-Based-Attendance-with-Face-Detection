package com.example;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/attendance")
public class AttendanceServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");

        List<AttendanceRecord> records = AttendanceManager.getAllRecords();
        StringBuilder json = new StringBuilder("{\"records\":[");
        for (int i = 0; i < records.size(); i++) {
            AttendanceRecord r = records.get(i);
            if (i > 0) json.append(',');
            json.append('{')
                .append("\"studentId\":\"").append(escape(r.getStudentId())).append("\",")
                .append("\"studentName\":\"").append(escape(r.getStudentName())).append("\",")
                .append("\"date\":\"").append(escape(r.getDate())).append("\",")
                .append("\"time\":\"").append(escape(r.getTime())).append("\",")
                .append("\"status\":\"").append(escape(r.getStatus())).append("\"")
                .append('}');
        }
        json.append("]}");
        response.getWriter().write(json.toString());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");

        String studentId = request.getParameter("studentId");
        String studentName = request.getParameter("studentName");
        String faceDetected = request.getParameter("faceDetected");

        if (!"true".equalsIgnoreCase(faceDetected)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"success\":false,\"message\":\"Face detection is required.\"}");
            return;
        }

        try {
            AttendanceRecord record =
                    AttendanceManager.markAttendance(studentId, studentName);
            response.getWriter().write("{\"success\":true,\"message\":\"Attendance marked successfully.\","
                    + "\"studentId\":\"" + escape(record.getStudentId()) + "\","
                    + "\"date\":\"" + record.getDate() + "\","
                    + "\"time\":\"" + record.getTime() + "\"}");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"success\":false,\"message\":\""
                    + escape(ex.getMessage()) + "\"}");
        }
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}
