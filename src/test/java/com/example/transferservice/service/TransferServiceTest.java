package com.example.transferservice.service;

import com.example.transferservice.dto.ConfirmOperationRequest;
import com.example.transferservice.dto.TransferRequest;
import com.example.transferservice.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private CardService cardService;

    @Mock
    private OperationService operationService;

    @InjectMocks
    private TransferService transferService;

    private Card testCardFrom;
    private Card testCardTo;
    private TransferRequest transferRequest;

    @BeforeEach
    void setUp() {
        testCardFrom = new Card();
        testCardFrom.setCardNumber("1234567812345678");
        testCardFrom.setCardHolder("Ivan Ivanov");
        testCardFrom.setValidTill("12/26");
        testCardFrom.setCvv("123");
        testCardFrom.setBalance(10000.0);

        testCardTo = new Card();
        testCardTo.setCardNumber("8765432187654321");
        testCardTo.setCardHolder("Petr Petrov");
        testCardTo.setValidTill("12/27");
        testCardTo.setCvv("456");
        testCardTo.setBalance(5000.0);

        Amount amount = new Amount();
        amount.setValue(1000);
        amount.setCurrency("RUB");

        transferRequest = new TransferRequest();
        transferRequest.setCardFromNumber("1234567812345678");
        transferRequest.setCardToNumber("8765432187654321");
        transferRequest.setCardFromValidTill("12/26");
        transferRequest.setCardFromCVV("123");
        transferRequest.setAmount(amount);
    }

    @Test
    void testInitiateTransferSuccess() {
        when(cardService.getCardByNumber("1234567812345678")).thenReturn(testCardFrom);
        when(cardService.getCardByNumber("8765432187654321")).thenReturn(testCardTo);
        when(operationService.saveOperation(any(Operation.class))).thenAnswer(invocation -> {
            Operation op = invocation.getArgument(0);
            op.setVerificationCode("1234"); // Устанавливаем код для теста
            return op;
        });

        String operationId = transferService.initiateTransfer(transferRequest);

        assertNotNull(operationId);
        verify(operationService, times(1)).saveOperation(any(Operation.class));
    }

    @Test
    void testInitiateTransferInsufficientFunds() {
        testCardFrom.setBalance(500.0);
        when(cardService.getCardByNumber("1234567812345678")).thenReturn(testCardFrom);

        assertThrows(RuntimeException.class, () -> transferService.initiateTransfer(transferRequest));
    }

    @Test
    void testInitiateTransferInvalidCard() {
        when(cardService.getCardByNumber("1234567812345678"))
                .thenThrow(new RuntimeException("Card not found: 1234567812345678"));

        assertThrows(RuntimeException.class, () -> transferService.initiateTransfer(transferRequest));
    }

    @Test
    void testConfirmOperationSuccess() {
        Operation operation = new Operation();
        operation.setOperationId("test-op-id");
        operation.setCardFromNumber("1234567812345678");
        operation.setCardToNumber("8765432187654321");
        operation.setAmount(1000);
        operation.setCurrency("RUB");
        operation.setStatus("PENDING");
        operation.setVerificationCode("1234");

        when(operationService.getOperationById("test-op-id")).thenReturn(operation);
        when(cardService.getCardByNumber("1234567812345678")).thenReturn(testCardFrom);
        when(cardService.getCardByNumber("8765432187654321")).thenReturn(testCardTo);

        ConfirmOperationRequest confirmRequest = new ConfirmOperationRequest();
        confirmRequest.setOperationId("test-op-id");
        confirmRequest.setCode("1234");

        boolean result = transferService.confirmOperation(confirmRequest);

        assertTrue(result);
        assertEquals("SUCCESS", operation.getStatus());
        assertNotNull(operation.getConfirmedAt());
        verify(cardService, times(2)).saveCard(any(Card.class));
        verify(operationService, times(1)).saveOperation(any(Operation.class));
    }

    @Test
    void testConfirmOperationInvalidCode() {
        Operation operation = new Operation();
        operation.setOperationId("test-op-id");
        operation.setCardFromNumber("1234567812345678");
        operation.setCardToNumber("8765432187654321");
        operation.setAmount(1000);
        operation.setCurrency("RUB");
        operation.setStatus("PENDING");
        operation.setVerificationCode("1234");

        when(operationService.getOperationById("test-op-id")).thenReturn(operation);

        ConfirmOperationRequest confirmRequest = new ConfirmOperationRequest();
        confirmRequest.setOperationId("test-op-id");
        confirmRequest.setCode("wrong-code");

        assertThrows(RuntimeException.class, () -> transferService.confirmOperation(confirmRequest));
    }

    @Test
    void testConfirmOperationAlreadyProcessed() {
        Operation operation = new Operation();
        operation.setOperationId("test-op-id");
        operation.setCardFromNumber("1234567812345678");
        operation.setCardToNumber("8765432187654321");
        operation.setAmount(1000);
        operation.setCurrency("RUB");
        operation.setStatus("SUCCESS");
        operation.setVerificationCode("1234");

        when(operationService.getOperationById("test-op-id")).thenReturn(operation);

        ConfirmOperationRequest confirmRequest = new ConfirmOperationRequest();
        confirmRequest.setOperationId("test-op-id");
        confirmRequest.setCode("1234");

        assertThrows(RuntimeException.class, () -> transferService.confirmOperation(confirmRequest));
    }

}