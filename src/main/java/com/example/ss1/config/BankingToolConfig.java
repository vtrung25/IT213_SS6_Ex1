package com.example.ss1.config;

import com.example.ss1.dto.TransferRequest;
import com.example.ss1.dto.TransferResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

@Configuration
public class BankingToolConfig {

    private static final Logger log = LoggerFactory.getLogger(BankingToolConfig.class);

    // Giả lập số dư cố định của tài khoản nguồn là 50,000,000 VND
    private static final BigDecimal MOCK_SENDER_BALANCE = new BigDecimal("50000000.00");

    @Bean
    @Description("Execute bank transfer transaction from sender to receiver. Checks validation constraints and balance before transferring.")
    public Function<TransferRequest, TransferResponse> bankTransferTool() {
        return request -> {
            log.info("Executing bankTransferTool with request details: {}", request);

            // 1. Thực hiện validation thủ công đối với request nhận từ LLM (Lập trình phòng thủ)
            try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
                Validator validator = factory.getValidator();
                Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
                
                if (!violations.isEmpty()) {
                    StringBuilder errorMsg = new StringBuilder("Dữ liệu giao dịch không hợp lệ: ");
                    for (ConstraintViolation<TransferRequest> violation : violations) {
                        errorMsg.append("[").append(violation.getPropertyPath())
                                .append(": ").append(violation.getMessage()).append("] ");
                    }
                    log.error("Validation failed for transfer request: {}", errorMsg);
                    return new TransferResponse(
                        null,
                        "FAILED",
                        errorMsg.toString().trim()
                    );
                }
            }

            // 2. Giả lập nghiệp vụ kiểm tra số dư và trừ tiền chuyển khoản
            if (MOCK_SENDER_BALANCE.compareTo(request.amount()) < 0) {
                String errorMsg = String.format("Giao dịch thất bại: Số dư tài khoản nguồn không đủ. Số dư hiện tại: %,.2f VND, Số tiền chuyển: %,.2f VND", 
                        MOCK_SENDER_BALANCE, request.amount());
                log.warn(errorMsg);
                return new TransferResponse(
                    null,
                    "FAILED",
                    errorMsg
                );
            }

            // Giao dịch thành công
            String transactionId = UUID.randomUUID().toString();
            String successMsg = String.format("Giao dịch chuyển khoản thành công từ tài khoản %s sang tài khoản %s thuộc ngân hàng %s với số tiền %s VND.",
                    request.senderAccountId(), request.receiverAccountNumber(), request.bankCode(), request.amount());
            log.info(successMsg);
            
            return new TransferResponse(
                transactionId,
                "SUCCESS",
                successMsg
            );
        };
    }
}
