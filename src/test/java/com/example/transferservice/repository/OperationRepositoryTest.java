
package com.example.transferservice.repository;

import com.example.transferservice.model.Operation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
public class OperationRepositoryTest {

    @Autowired
    private OperationRepository operationRepository;

    @Test
    public void testSaveAndFindOperation() {
        // Given
        Operation operation = new Operation();
        operation.setOperationId("test-op-1");
        operation.setCardFromNumber("1234567812345678");
        operation.setCardToNumber("8765432187654321");
        operation.setAmount(1000);
        operation.setCurrency("RUB");
        operation.setStatus("PENDING");
        operation.setCreatedAt(LocalDateTime.now());

        // When
        operationRepository.save(operation);
        Optional<Operation> found = operationRepository.findById("test-op-1");

        // Then
        assertTrue(found.isPresent());
        assertEquals("1234567812345678", found.get().getCardFromNumber());
        assertEquals(1000, found.get().getAmount());
    }

    @Test
    public void testUpdateOperationStatus() {
        // Given
        Operation operation = new Operation();
        operation.setOperationId("test-op-2");
        operation.setCardFromNumber("1234567812345678");
        operation.setCardToNumber("8765432187654321");
        operation.setAmount(500);
        operation.setCurrency("USD");
        operation.setStatus("PENDING");
        operation.setCreatedAt(LocalDateTime.now());
        operationRepository.save(operation);

        // When
        Optional<Operation> found = operationRepository.findById("test-op-2");
        found.ifPresent(op -> {
            op.setStatus("SUCCESS");
            op.setConfirmedAt(LocalDateTime.now());
            operationRepository.save(op);
        });

        // Then
        Optional<Operation> updated = operationRepository.findById("test-op-2");
        assertTrue(updated.isPresent());
        assertEquals("SUCCESS", updated.get().getStatus());
        assertNotNull(updated.get().getConfirmedAt());
    }
}
