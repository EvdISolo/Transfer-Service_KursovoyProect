package com.example.transferservice.service;

import com.example.transferservice.dto.ConfirmOperationRequest;
import com.example.transferservice.dto.TransferRequest;
import com.example.transferservice.model.*;
import com.example.transferservice.repository.CardRepository;
import com.example.transferservice.repository.OperationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TransferService {

    private final CardRepository cardRepository;
    private final OperationRepository operationRepository;

    public TransferService(CardRepository cardRepository, OperationRepository operationRepository) {
        this.cardRepository = cardRepository;
        this.operationRepository = operationRepository;
    }

    @Transactional
    public String initiateTransfer(TransferRequest request) {
        // Проверяем карту отправителя
        Card cardFrom = cardRepository.findById(request.getCardFromNumber())
                .orElseThrow(() -> new RuntimeException("Card not found: " + request.getCardFromNumber()));

        // Проверяем валидность карты
        if (!cardFrom.getValidTill().equals(request.getCardFromValidTill())) {
            throw new RuntimeException("Invalid card expiry date");
        }

        if (!cardFrom.getCvv().equals(request.getCardFromCVV())) {
            throw new RuntimeException("Invalid CVV");
        }

        // Проверяем баланс
        if (cardFrom.getBalance() < request.getAmount().getValue()) {
            throw new RuntimeException("Insufficient funds");
        }

        // Проверяем карту получателя
        Card cardTo = cardRepository.findById(request.getCardToNumber())
                .orElseThrow(() -> new RuntimeException("Receiver card not found: " + request.getCardToNumber()));

        // Создаем операцию
        Operation operation = new Operation();
        operation.setOperationId(UUID.randomUUID().toString());
        operation.setCardFromNumber(request.getCardFromNumber());
        operation.setCardToNumber(request.getCardToNumber());
        operation.setAmount(request.getAmount().getValue());
        operation.setCurrency(request.getAmount().getCurrency());
        operation.setStatus("PENDING");
        operation.setVerificationCode(generateVerificationCode());
        operation.setCreatedAt(LocalDateTime.now());

        operationRepository.save(operation);

        return operation.getOperationId();
    }

    @Transactional
    public boolean confirmOperation(ConfirmOperationRequest request) {
        Operation operation = operationRepository.findById(request.getOperationId())
                .orElseThrow(() -> new RuntimeException("Operation not found"));

        // Проверяем статус
        if (!"PENDING".equals(operation.getStatus())) {
            throw new RuntimeException("Operation already processed");
        }

        // Проверяем код подтверждения (с защитой от null)
        String storedCode = operation.getVerificationCode();
        String providedCode = request.getCode();

        if (storedCode == null || providedCode == null || !storedCode.equals(providedCode)) {
            throw new RuntimeException("Invalid verification code");
        }

        // Находим карты
        Card cardFrom = cardRepository.findById(operation.getCardFromNumber())
                .orElseThrow(() -> new RuntimeException("Sender card not found"));

        Card cardTo = cardRepository.findById(operation.getCardToNumber())
                .orElseThrow(() -> new RuntimeException("Receiver card not found"));

        // Выполняем перевод
        cardFrom.setBalance(cardFrom.getBalance() - operation.getAmount());
        cardTo.setBalance(cardTo.getBalance() + operation.getAmount());

        // Обновляем статус операции
        operation.setStatus("SUCCESS");
        operation.setConfirmedAt(LocalDateTime.now());

        cardRepository.save(cardFrom);
        cardRepository.save(cardTo);
        operationRepository.save(operation);

        return true;
    }

    private String generateVerificationCode() {
        // Генерируем 4-значный код
        return String.format("%04d", (int) (Math.random() * 10000));
    }
}
