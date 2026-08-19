package com.example.ss1.dto;

public record TransferResponse(
    String transactionId,
    String status, // SUCCESS or FAILED
    String message
) {}
