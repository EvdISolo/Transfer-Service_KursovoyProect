package com.example.transferservice.service;

import com.example.transferservice.model.Operation;
import com.example.transferservice.repository.OperationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperationService {
    private final OperationRepository operationRepository;

    public OperationService(OperationRepository operationRepository) {
        this.operationRepository = operationRepository;
    }

    public List<Operation> getAllOperations() {
        return operationRepository.findAll();
    }

    public Operation getOperationById(String operationId) {
        return operationRepository.findById(operationId)
                .orElseThrow(() -> new RuntimeException("Operation not found: " + operationId));
    }

    public Operation saveOperation(Operation operation) {
        return operationRepository.save(operation);
    }
}