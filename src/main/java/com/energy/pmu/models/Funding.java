package com.energy.pmu.models;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "funding", schema = "public")

@NamedQueries({
    @NamedQuery(
        name = "Funding.findAll",
        query = "SELECT f FROM Funding f"
    ),

    @NamedQuery(
        name = "Funding.findByProject",
        query = "SELECT f FROM Funding f "
              + "WHERE f.project.projectId = :projectId"
    ),

    @NamedQuery(
        name = "Funding.findApproved",
        query = "SELECT f FROM Funding f "
              + "WHERE f.fundingStatus = 'Approved'"
    )
})

public class Funding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fundingid")
    private int fundingId;

    @OneToOne(optional = false)
    @JoinColumn(name = "projectid",
                nullable = false, unique = true)
    private Project project;

    @ManyToOne(optional = false)
    @JoinColumn(name = "orgid", nullable = false)
    private Organization organization;

    @Column(name = "fundingamount",
            precision = 12, scale = 2)
    private BigDecimal fundingAmount;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "fundingdate")
    private LocalDate fundingDate;

    @Column(name = "fundingstatus", length = 50)
    private String fundingStatus;

    @Column(name = "committedamount",
            precision = 12, scale = 2)
    private BigDecimal committedAmount;

    @Column(name = "disbursedamount",
            precision = 12, scale = 2)
    private BigDecimal disbursedAmount;

    @Column(name = "disbursementasofdate")
    private LocalDate disbursementAsOfDate;

    @Column(name = "expecteddisbursementamount",
            precision = 12, scale = 2)
    private BigDecimal expectedDisbursementAmount;

    @Column(name = "expecteddisbursementuntil")
    private LocalDate expectedDisbursementUntil;

    public Funding() {
    }

    public Funding(
            int fundingId,
            Project project,
            Organization organization,
            BigDecimal fundingAmount,
            String currency,
            LocalDate fundingDate,
            String fundingStatus,
            BigDecimal committedAmount,
            BigDecimal disbursedAmount,
            LocalDate disbursementAsOfDate,
            BigDecimal expectedDisbursementAmount,
            LocalDate expectedDisbursementUntil) {

        this.fundingId = fundingId;
        this.project = project;
        this.organization = organization;
        this.fundingAmount = fundingAmount;
        this.currency = currency;
        this.fundingDate = fundingDate;
        this.fundingStatus = fundingStatus;
        this.committedAmount = committedAmount;
        this.disbursedAmount = disbursedAmount;
        this.disbursementAsOfDate = disbursementAsOfDate;
        this.expectedDisbursementAmount =
                expectedDisbursementAmount;
        this.expectedDisbursementUntil =
                expectedDisbursementUntil;
    }

    public int getFundingId() {
        return fundingId;
    }

    public Project getProject() {
        return project;
    }

    public Organization getOrganization() {
        return organization;
    }

    public BigDecimal getFundingAmount() {
        return fundingAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public LocalDate getFundingDate() {
        return fundingDate;
    }

    public String getFundingStatus() {
        return fundingStatus;
    }

    public BigDecimal getCommittedAmount() {
        return committedAmount;
    }

    public BigDecimal getDisbursedAmount() {
        return disbursedAmount;
    }

    public LocalDate getDisbursementAsOfDate() {
        return disbursementAsOfDate;
    }

    public BigDecimal getExpectedDisbursementAmount() {
        return expectedDisbursementAmount;
    }

    public LocalDate getExpectedDisbursementUntil() {
        return expectedDisbursementUntil;
    }
}