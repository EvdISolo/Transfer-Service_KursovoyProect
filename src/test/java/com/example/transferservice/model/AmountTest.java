

        package com.example.transferservice.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AmountTest {

    @Test
    void testAmountCreation() {
        Amount amount = new Amount();
        amount.setValue(1000);
        amount.setCurrency("RUB");

        assertEquals(1000, amount.getValue());
        assertEquals("RUB", amount.getCurrency());
    }

    @Test
    void testAmountSettersAndGetters() {
        Amount amount = new Amount();

        amount.setValue(5000);
        amount.setCurrency("USD");

        assertEquals(5000, amount.getValue());
        assertEquals("USD", amount.getCurrency());
    }
}
