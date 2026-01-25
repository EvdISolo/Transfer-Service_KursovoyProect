package com.example.transferservice.service;

import com.example.transferservice.dto.ConfirmOperationRequest;
import com.example.transferservice.dto.TransferRequest;
import com.example.transferservice.model.Card;
import com.example.transferservice.model.Operation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TransferService {

    private final CardService cardService;
    private final OperationService operationService;

    public TransferService(CardService cardService, OperationService operationService) {
        this.cardService = cardService;
        this.operationService = operationService;
    }

    @Transactional
    public String initiateTransfer(TransferRequest request) {
        // Проверка карты отправителя
        Card cardFrom = cardService.getCardByNumber(request.getCardFromNumber());

        if (!cardFrom.getValidTill().equals(request.getCardFromValidTill())) {
            throw new RuntimeException("Invalid card expiry date");
        }

        if (!cardFrom.getCvv().equals(request.getCardFromCVV())) {
            throw new RuntimeException("Invalid CVV");
        }

        if (cardFrom.getBalance() < request.getAmount().getValue()) {
            throw new RuntimeException("Insufficient funds");
        }

        // Карта получателя
        Card cardTo = cardService.getCardByNumber(request.getCardToNumber());

        // Создание операции
        Operation operation = new Operation();
        operation.setOperationId(UUID.randomUUID().toString());
        operation.setCardFromNumber(request.getCardFromNumber());
        operation.setCardToNumber(request.getCardToNumber());
        operation.setAmount(request.getAmount().getValue());
        operation.setCurrency(request.getAmount().getCurrency());
        operation.setStatus("PENDING");
        operation.setVerificationCode(generateVerificationCode());
        operation.setCreatedAt(LocalDateTime.now());

        operationService.saveOperation(operation);

        return operation.getOperationId();
    }

    @Transactional
    public boolean confirmOperation(ConfirmOperationRequest request) {
        Operation operation = operationService.getOperationById(request.getOperationId());

        if (!"PENDING".equals(operation.getStatus())) {
            throw new RuntimeException("Operation already processed");
        }

        String storedCode = operation.getVerificationCode();
        String providedCode = request.getCode();

        if (storedCode == null || !storedCode.equals(providedCode)) {
            throw new RuntimeException("Invalid verification code");
        }


        Card cardFrom = cardService.getCardByNumber(operation.getCardFromNumber());
        Card cardTo = cardService.getCardByNumber(operation.getCardToNumber());


        cardFrom.setBalance(cardFrom.getBalance() - operation.getAmount());
        cardTo.setBalance(cardTo.getBalance() + operation.getAmount());


        operation.setStatus("SUCCESS");
        operation.setConfirmedAt(LocalDateTime.now());


        cardService.saveCard(cardFrom);
        cardService.saveCard(cardTo);
        operationService.saveOperation(operation);

        return true;
    }

    private String generateVerificationCode() {
        return String.format("%04d", (int) (Math.random() * 10000));
    }
}