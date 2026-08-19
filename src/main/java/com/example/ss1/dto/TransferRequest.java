package com.example.ss1.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record TransferRequest(
    @NotNull(message = "ID tài khoản nguồn không được để trống (senderAccountId)")
    Long senderAccountId,

    @NotBlank(message = "Số tài khoản nhận không được để trống (receiverAccountNumber)")
    String receiverAccountNumber,

    @NotBlank(message = "Mã ngân hàng nhận không được để trống (bankCode)")
    @Pattern(
        regexp = "^(VCB|TCB|MB|BIDV|CTG|ACB|VPB|TPB|VIB|MSB)$",
        message = "Mã ngân hàng nhận không hợp lệ. Chỉ hỗ trợ: VCB, TCB, MB, BIDV, CTG, ACB, VPB, TPB, VIB, MSB"
    )
    String bankCode,

    @NotNull(message = "Số tiền chuyển khoản không được để trống (amount)")
    @DecimalMin(
        value = "10000",
        message = "Số tiền chuyển khoản phải từ 10,000 VND trở lên"
    )
    BigDecimal amount,

    String description
) {}
