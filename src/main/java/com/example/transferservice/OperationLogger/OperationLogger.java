package com.example.transferservice.OperationLogger;

import org.springframework.stereotype.Component;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class OperationLogger {

    private static final String LOG_FILE = "transfer-service.log";
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void logOperation(String cardFrom, String cardTo,
                             double amount, double commission,
                             String result) {
        String timestamp = LocalDateTime.now().format(DATE_FORMAT);
        String logEntry = String.format(
                "%s | From: %s | To: %s | Amount: %.2f | Commission: %.2f | Result: %s%n",
                timestamp, cardFrom, cardTo, amount, commission, result
        );

        try (FileWriter writer = new FileWriter(LOG_FILE, true)) {
            writer.write(logEntry);
        } catch (IOException e) {
            System.err.println("Failed to write to log file: " + e.getMessage());
        }


        System.out.print(logEntry);
    }
}