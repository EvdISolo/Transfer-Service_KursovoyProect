package com.example.transferservice.model;

public class ConfirmResponse {
    private String operationId;

    public ConfirmResponse() {
    }

    public ConfirmResponse(String operationId) {
        this.operationId = operationId;
    }


    public String getOperationId() {
        return operationId;
    }

    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }
}
