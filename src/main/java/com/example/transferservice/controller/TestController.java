package com.example.transferservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

        import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/tables")
    public List<Map<String, Object>> getAllTables() {
        return jdbcTemplate.queryForList(
                "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'PUBLIC'"
        );
    }

    @GetMapping("/operations")
    public List<Map<String, Object>> getAllOperations() {
        return jdbcTemplate.queryForList("SELECT * FROM operations");
    }

    @GetMapping("/cards")
    public List<Map<String, Object>> getAllCards() {
        return jdbcTemplate.queryForList("SELECT * FROM cards");
    }

    @PostMapping("/test-insert")
    public String testInsert() {
        String operationId = UUID.randomUUID().toString();
        String verificationCode = String.valueOf((int)(Math.random() * 9000) + 1000);

        try {
            jdbcTemplate.update(
                    "INSERT INTO operations (operation_id, verification_code, status, amount, card_from_number, card_to_number) " +
                            "VALUES (?, ?, 'PENDING', 1000, '1234567812345678', '8765432187654321')",
                    operationId, verificationCode
            );
            return "Test operation inserted with ID: " + operationId + ", Code: " + verificationCode;
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
