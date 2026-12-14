package com.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class AttendanceManager {
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private AttendanceManager() {}

    /*
     * Optional override:
     *   -Dattendance.file=C:/attendance/attendance.csv
     *
     * Default: ${catalina.base}/attendance/attendance.csv
     */
    private static Path attendanceFile() throws IOException {
        String configured = System.getProperty("attendance.file");
        Path file;
        if (configured != null && !configured.isBlank()) {
            file = Paths.get(configured).toAbsolutePath();
        } else {
            String catalinaBase = System.getProperty(
                    "catalina.base", System.getProperty("user.home"));
            file = Paths.get(catalinaBase, "attendance", "attendance.csv");
        }

        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        if (Files.notExists(file)) {
            Files.createFile(file);
            Files.writeString(file, "studentId,studentName,date,time,status\n",
                    StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        }
        return file;
    }

    public static synchronized AttendanceRecord markAttendance(
            String studentId, String studentName) throws IOException {

        String cleanId = clean(studentId);
        String cleanName = clean(studentName);

        if (cleanId.isBlank() || cleanName.isBlank()) {
            throw new IllegalArgumentException("Student ID and name are required.");
        }
        if (cleanId.length() > 30 || cleanName.length() > 80) {
            throw new IllegalArgumentException("Student ID or name is too long.");
        }

        Path file = attendanceFile();
        String today = LocalDate.now().toString();

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }
                List<String> columns = parseCsvLine(line);
                if (columns.size() >= 3
                        && columns.get(0).equalsIgnoreCase(cleanId)
                        && columns.get(2).equals(today)) {
                    throw new IllegalStateException(
                            "Attendance has already been marked for this student today.");
                }
            }
        }

        String time = LocalTime.now().format(TIME_FORMAT);
        AttendanceRecord record =
                new AttendanceRecord(cleanId, cleanName, today, time, "Present");

        try (BufferedWriter writer = Files.newBufferedWriter(
                file, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            writer.write(csv(cleanId) + "," + csv(cleanName) + ","
                    + today + "," + time + ",Present");
            writer.newLine();
        }
        return record;
    }

    public static synchronized List<AttendanceRecord> getAllRecords() throws IOException {
        Path file = attendanceFile();
        List<AttendanceRecord> records = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }
                List<String> c = parseCsvLine(line);
                if (c.size() >= 5) {
                    records.add(new AttendanceRecord(c.get(0), c.get(1),
                            c.get(2), c.get(3), c.get(4)));
                }
            }
        }
        return records;
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim().replaceAll("[\\r\\n]", " ");
    }

    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (ch == ',' && !quoted) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        values.add(current.toString());
        return values;
    }
}
