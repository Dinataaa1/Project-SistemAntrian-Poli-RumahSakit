package view;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

final class DiagnosticLog {
    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").withZone(ZoneId.systemDefault());
    private static final Path LOG_PATH = resolveLogPath();

    private DiagnosticLog() {
    }

    static Path getLogPath() {
        return LOG_PATH;
    }

    static synchronized void info(String component, String message) {
        write("INFO", component, message, null);
    }

    static synchronized void warn(String component, String message) {
        write("WARN", component, message, null);
    }

    static synchronized void error(String component, String message, Throwable error) {
        write("ERROR", component, message, error);
    }

    private static void write(String level, String component, String message, Throwable error) {
        StringBuilder entry = new StringBuilder()
                .append(TIMESTAMP.format(Instant.now()))
                .append(" [").append(level).append("] [").append(component).append("] ")
                .append(message);
        if (error != null) {
            StringWriter stackTrace = new StringWriter();
            error.printStackTrace(new PrintWriter(stackTrace));
            entry.append(System.lineSeparator()).append(stackTrace);
        }

        String line = entry.toString();
        System.err.println(line);
        try {
            Path parent = LOG_PATH.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(LOG_PATH, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException logError) {
            System.err.println("[DiagnosticLog] Gagal menulis " + LOG_PATH + ": " + logError.getMessage());
        }
    }

    private static Path resolveLogPath() {
        String configuredPath = System.getProperty("rs.diagnostics.log.path");
        if (configuredPath != null && !configuredPath.trim().isEmpty()) {
            return Paths.get(configuredPath.trim()).toAbsolutePath();
        }
        return Paths.get(System.getProperty("java.io.tmpdir"), "rs-sehat-sentosa-diagnostics.log");
    }
}
