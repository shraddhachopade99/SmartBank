
package com.smartbank.dto;

import java.math.BigDecimal;

public class TransferResponse {

    private String message;
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal transferredAmount;
    private BigDecimal remainingBalance;
    private BigDecimal destinationBalance;

    public TransferResponse(
            String message,
            Long fromAccountId,
            Long toAccountId,
            BigDecimal transferredAmount,
            BigDecimal remainingBalance,
            BigDecimal destinationBalance) {
        this.message = message;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.transferredAmount = transferredAmount;
        this.remainingBalance = remainingBalance;
        this.destinationBalance = destinationBalance;
    }

    public String getMessage() { return message; }
    public Long getFromAccountId() { return fromAccountId; }
    public Long getToAccountId() { return toAccountId; }
    public BigDecimal getTransferredAmount() { return transferredAmount; }
    public BigDecimal getRemainingBalance() { return remainingBalance; }
    public BigDecimal getDestinationBalance() { return destinationBalance; }
}
