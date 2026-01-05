package com.example.transferservice.controller;

import com.example.transferservice.dto.ConfirmOperationRequest;
import com.example.transferservice.dto.TransferRequest;
import com.example.transferservice.dto.TransferResponse;
import com.example.transferservice.dto.ConfirmOperationResponse;
import com.example.transferservice.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(@Valid @RequestBody TransferRequest request) {
        log.info("Received transfer request for card: {}", request.getCardFromNumber());
        String operationId = transferService.initiateTransfer(request);
        TransferResponse response = new TransferResponse(operationId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/confirmOperation")
    public ResponseEntity<ConfirmOperationResponse> confirmOperation(@Valid @RequestBody ConfirmOperationRequest request) {
        log.info("Received confirm operation request for ID: {}", request.getOperationId());
        boolean success = transferService.confirmOperation(request);
        ConfirmOperationResponse response = new ConfirmOperationResponse(success);
        return ResponseEntity.ok(response);
    }
}
