package com.townclinic.clinicops;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class LogManager {
    private static LogManager instance;
    private static final String LOG_DIR = "log";
    private static final String LOG_FILE = "log/audit.log";

    /**
     * Private constructor enforces Singleton pattern.
     * Ensures log directory exists.
     */
    private LogManager() {
        try {
            File dir = new File(LOG_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
        } catch (Exception e) {
            System.err.println("Failed to initialize LogManager: " + e.getMessage());
        }
    }

    /**
     * Get the single global instance of LogManager.
     *
     * @return LogManager instance.
     */
    public static synchronized LogManager getInstance() {
        if (instance == null) {
            instance = new LogManager();
        }
        return instance;
    }

    /**
     * Helper to write log entry with timestamp and level.
     */
    private synchronized void writeLog(String level, String message) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String logEntry = String.format("[%s] [%s] %s", timestamp, level, message);
        try (FileWriter fw = new FileWriter(LOG_FILE, true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println(logEntry);
        } catch (IOException e) {
            System.err.println("Failed to write log to file: " + e.getMessage());
        }
    }

    public void info(String message) {
        writeLog("INFO", message);
    }

    public void warn(String message) {
        writeLog("WARNING", message);
    }

    public void error(String message) {
        writeLog("ERROR", message);
    }

    /**
     * Reads all logged entries from the audit file.
     *
     * @return List of log strings.
     */
    public List<String> readLogs() {
        try {
            File file = new File(LOG_FILE);
            if (!file.exists()) {
                return Collections.emptyList();
            }
            return Files.readAllLines(Paths.get(LOG_FILE));
        } catch (IOException e) {
            System.err.println("Failed to read log file: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
