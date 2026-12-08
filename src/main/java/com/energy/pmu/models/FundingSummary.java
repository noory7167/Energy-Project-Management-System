
package com.energy.pmu.models;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FundingSummary {

    private final BigDecimal fundingAmount;
    private final BigDecimal disbursedAmount;
    private final String currency;
    private final String status;

    public FundingSummary(
            BigDecimal fundingAmount,
            BigDecimal disbursedAmount,
            String currency,
            String status) {

        this.fundingAmount = fundingAmount;
        this.disbursedAmount = disbursedAmount;
        this.currency = currency;
        this.status = status;
    }

    public BigDecimal getFundingAmount() {
        return fundingAmount;
    }

    public BigDecimal getDisbursedAmount() {
        return disbursedAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getStatus() {
        return status;
    }

    public boolean isApproved() {
        return "Approved".equals(status);
    }

    public BigDecimal getDisbursementPercentage() {

        if (!isApproved()
                || fundingAmount == null
                || disbursedAmount == null
                || fundingAmount.compareTo(BigDecimal.ZERO) <= 0) {

            return null;
        }

        return disbursedAmount
                .multiply(new BigDecimal("100"))
                .divide(fundingAmount, 2, RoundingMode.HALF_UP);
    }
}
