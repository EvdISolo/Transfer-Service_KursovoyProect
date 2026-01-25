package com.example.transferservice.controller;

import com.example.transferservice.dto.ConfirmOperationRequest;
import com.example.transferservice.dto.TransferRequest;
import com.example.transferservice.dto.TransferResponse;
import com.example.transferservice.service.TransferService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transfer")
@CrossOrigin(origins = "*") // Добавляем CORS поддержку
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> transfer(@RequestBody TransferRequest request) {
        String operationId = transferService.initiateTransfer(request);
        TransferResponse response = new TransferResponse();
        response.setOperationId(operationId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/confirm")
    public ResponseEntity<TransferResponse> confirmOperation(@RequestBody ConfirmOperationRequest request) {
        boolean success = transferService.confirmOperation(request);
        TransferResponse response = new TransferResponse();
        response.setOperationId(request.getOperationId());
        return ResponseEntity.ok(response);
    }
}