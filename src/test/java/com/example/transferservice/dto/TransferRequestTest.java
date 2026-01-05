
        package com.example.transferservice.dto;

import com.example.transferservice.model.Amount;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransferRequestTest {

    @Test
    void testTransferRequestCreation() {
        TransferRequest request = new TransferRequest();
        request.setCardFromNumber("1234567812345678");
        request.setCardFromValidTill("12/26");
        request.setCardFromCVV("123");
        request.setCardToNumber("8765432187654321");

        Amount amount = new Amount();
        amount.setValue(1000);
        amount.setCurrency("RUB");
        request.setAmount(amount);

        assertEquals("1234567812345678", request.getCardFromNumber());
        assertEquals("12/26", request.getCardFromValidTill());
        assertEquals("123", request.getCardFromCVV());
        assertEquals("8765432187654321", request.getCardToNumber());
        assertEquals(1000, request.getAmount().getValue());
        assertEquals("RUB", request.getAmount().getCurrency());
    }
}
