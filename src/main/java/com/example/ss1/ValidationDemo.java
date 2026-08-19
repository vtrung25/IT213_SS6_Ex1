package com.example.ss1;

import com.example.ss1.dto.TransferRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.util.Set;

public class ValidationDemo {
    public static void main(String[] args) {
        System.out.println("=== RUNNING RIKKEIPAY TRANSFER REQUEST VALIDATION DEMO ===");

        // Initialize Validation Factory
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            // 1. Create a completely invalid request
            System.out.println("\n--- TEST CASE 1: Completely Invalid Request ---");
            TransferRequest invalidRequest = new TransferRequest(
                null,                   // senderAccountId is null
                "",                     // receiverAccountNumber is empty
                "INVALID_BANK",         // bankCode is invalid
                new BigDecimal("5000"),  // amount is less than 10000 VND
                "Test chuyen khoan loi"
            );

            System.out.println("Input request info:");
            System.out.println("  Sender Account ID: " + invalidRequest.senderAccountId());
            System.out.println("  Receiver Account Number: '" + invalidRequest.receiverAccountNumber() + "'");
            System.out.println("  Bank Code: '" + invalidRequest.bankCode() + "'");
            System.out.println("  Amount: " + invalidRequest.amount() + " VND");
            System.out.println("  Description: " + invalidRequest.description());

            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(invalidRequest);

            System.out.println("\n[VALIDATION RESULT] Found " + violations.size() + " violation(s):");
            for (ConstraintViolation<TransferRequest> violation : violations) {
                System.out.println("  - Field '" + violation.getPropertyPath() + "': " + violation.getMessage());
            }

            // 2. Create a partially invalid request (e.g., amount = 20000 but bankCode invalid)
            System.out.println("\n--- TEST CASE 2: Partially Invalid Request (Unsupported Bank) ---");
            TransferRequest unsupportedBankRequest = new TransferRequest(
                123456L,
                "999999999",
                "XYZ_BANK", // unsupported bank
                new BigDecimal("20000"),
                "Chuyen khoan hop le ngoai tru ngan hang"
            );

            Set<ConstraintViolation<TransferRequest>> violations2 = validator.validate(unsupportedBankRequest);
            System.out.println("[VALIDATION RESULT] Found " + violations2.size() + " violation(s):");
            for (ConstraintViolation<TransferRequest> violation : violations2) {
                System.out.println("  - Field '" + violation.getPropertyPath() + "': " + violation.getMessage());
            }

            // 3. Create a valid request
            System.out.println("\n--- TEST CASE 3: Valid Request ---");
            TransferRequest validRequest = new TransferRequest(
                123456L,
                "999999999",
                "VCB",
                new BigDecimal("15000"),
                "Chuyen khoan thanh toan hoa don"
            );

            Set<ConstraintViolation<TransferRequest>> violations3 = validator.validate(validRequest);
            if (violations3.isEmpty()) {
                System.out.println("[VALIDATION RESULT] Request is perfectly VALID! No violations found.");
            } else {
                System.out.println("[VALIDATION RESULT] Unexpected violations: " + violations3.size());
            }
        } catch (Exception e) {
            System.err.println("Error initializing validation factory: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
