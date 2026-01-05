
package com.example.transferservice.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConfirmOperationRequestTest {

    @Test
    void testConfirmOperationRequestCreation() {
        ConfirmOperationRequest request = new ConfirmOperationRequest();
        request.setOperationId("test-op-id-123");
        request.setCode("1234");

        assertEquals("test-op-id-123", request.getOperationId());
        assertEquals("1234", request.getCode());
    }
}
