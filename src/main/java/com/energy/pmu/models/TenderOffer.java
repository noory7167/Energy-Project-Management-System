package com.energy.pmu.models;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tenderoffer", schema = "public")

@NamedQueries({
    @NamedQuery(
        name = "TenderOffer.findAll",
        query = "SELECT o FROM TenderOffer o"
    ),

    @NamedQuery(
        name = "TenderOffer.findByTender",
        query = "SELECT o FROM TenderOffer o "
              + "WHERE o.tender.tenderId = :tenderId"
    ),

    @NamedQuery(
        name = "TenderOffer.findSelected",
        query = "SELECT o FROM TenderOffer o "
              + "WHERE o.tender.tenderId = :tenderId "
              + "AND o.selected = true"
    )
})

public class TenderOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "offerid")
    private int offerId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tenderid", nullable = false)
    private Tender tender;

    @ManyToOne(optional = false)
    @JoinColumn(name = "orgid", nullable = false)
    private Organization organization;

    @Column(name = "offeramount",
            precision = 12, scale = 2)
    private BigDecimal offerAmount;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "submissiondate")
    private LocalDate submissionDate;

    @Column(name = "offerstatus", length = 50)
    private String offerStatus;

    @Column(name = "technicalevaluationresult",
            columnDefinition = "TEXT")
    private String technicalEvaluationResult;

    @Column(name = "financialevaluationresult",
            columnDefinition = "TEXT")
    private String financialEvaluationResult;

    @Column(name = "evaluationnotes",
            columnDefinition = "TEXT")
    private String evaluationNotes;

    @Column(name = "relevantdecisions",
            columnDefinition = "TEXT")
    private String relevantDecisions;

    @Column(name = "isselected", nullable = false)
    private boolean selected;

    public TenderOffer() {
    }

    public TenderOffer(
            int offerId,
            Tender tender,
            Organization organization,
            BigDecimal offerAmount,
            String currency,
            LocalDate submissionDate,
            String offerStatus,
            String technicalEvaluationResult,
            String financialEvaluationResult,
            String evaluationNotes,
            String relevantDecisions,
            boolean selected) {

        this.offerId = offerId;
        this.tender = tender;
        this.organization = organization;
        this.offerAmount = offerAmount;
        this.currency = currency;
        this.submissionDate = submissionDate;
        this.offerStatus = offerStatus;
        this.technicalEvaluationResult =
                technicalEvaluationResult;
        this.financialEvaluationResult =
                financialEvaluationResult;
        this.evaluationNotes = evaluationNotes;
        this.relevantDecisions = relevantDecisions;
        this.selected = selected;
    }

    public int getOfferId() {
        return offerId;
    }

    public Tender getTender() {
        return tender;
    }

    public Organization getOrganization() {
        return organization;
    }

    public BigDecimal getOfferAmount() {
        return offerAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public LocalDate getSubmissionDate() {
        return submissionDate;
    }

    public String getOfferStatus() {
        return offerStatus;
    }

    public String getTechnicalEvaluationResult() {
        return technicalEvaluationResult;
    }

    public String getFinancialEvaluationResult() {
        return financialEvaluationResult;
    }

    public String getEvaluationNotes() {
        return evaluationNotes;
    }

    public String getRelevantDecisions() {
        return relevantDecisions;
    }

    public boolean isSelected() {
        return selected;
    }
}