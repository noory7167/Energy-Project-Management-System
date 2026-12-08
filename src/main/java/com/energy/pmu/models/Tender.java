package com.energy.pmu.models;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tender", schema = "public")

@NamedQueries({
    @NamedQuery(
        name = "Tender.findAll",
        query = "SELECT t FROM Tender t "
              + "ORDER BY t.tenderId DESC"
    ),

    @NamedQuery(
        name = "Tender.findByProject",
        query = "SELECT t FROM Tender t "
              + "WHERE t.project.projectId = :projectId"
    ),

    @NamedQuery(
        name = "Tender.findByStatus",
        query = "SELECT t FROM Tender t "
              + "WHERE t.tenderStatus = :status"
    ),

    @NamedQuery(
        name = "Tender.findUpcomingDeadlines",
        query = "SELECT t FROM Tender t "
              + "WHERE t.tenderStatus = 'Published' "
              + "AND t.submissionDeadline "
              + "BETWEEN :startDate AND :endDate "
              + "ORDER BY t.submissionDeadline"
    )
})

public class Tender {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tenderid")
    private int tenderId;

    @OneToOne(optional = false)
    @JoinColumn(name = "projectid",
                nullable = false, unique = true)
    private Project project;

    @Column(name = "tenderreferencenumber", length = 100)
    private String tenderReferenceNumber;

    @Column(name = "tendertitle", length = 200)
    private String tenderTitle;

    @Column(name = "preparationdate")
    private LocalDate preparationDate;

    @Column(name = "announcementdate")
    private LocalDate announcementDate;

    @Column(name = "openingdate")
    private LocalDate openingDate;

    @Column(name = "submissiondeadline")
    private LocalDate submissionDeadline;

    @Column(name = "evaluationdate")
    private LocalDate evaluationDate;

    @Column(name = "decisiondate")
    private LocalDate decisionDate;

    @Column(name = "publicationchannel", length = 100)
    private String publicationChannel;

    @Column(name = "tenderstatus", length = 50)
    private String tenderStatus;

    @Column(name = "relevantdocuments",
            columnDefinition = "TEXT")
    private String relevantDocuments;

    @Column(name = "contractedamount",
            precision = 12, scale = 2)
    private BigDecimal contractedAmount;

    @Column(name = "contractsigningdate")
    private LocalDate contractSigningDate;

    @Column(name = "contractclosuredate")
    private LocalDate contractClosureDate;

    public Tender() {
    }

    public Tender(
            int tenderId,
            Project project,
            String tenderReferenceNumber,
            String tenderTitle,
            LocalDate preparationDate,
            LocalDate announcementDate,
            LocalDate openingDate,
            LocalDate submissionDeadline,
            LocalDate evaluationDate,
            LocalDate decisionDate,
            String publicationChannel,
            String tenderStatus,
            String relevantDocuments,
            BigDecimal contractedAmount,
            LocalDate contractSigningDate,
            LocalDate contractClosureDate) {

        this.tenderId = tenderId;
        this.project = project;
        this.tenderReferenceNumber = tenderReferenceNumber;
        this.tenderTitle = tenderTitle;
        this.preparationDate = preparationDate;
        this.announcementDate = announcementDate;
        this.openingDate = openingDate;
        this.submissionDeadline = submissionDeadline;
        this.evaluationDate = evaluationDate;
        this.decisionDate = decisionDate;
        this.publicationChannel = publicationChannel;
        this.tenderStatus = tenderStatus;
        this.relevantDocuments = relevantDocuments;
        this.contractedAmount = contractedAmount;
        this.contractSigningDate = contractSigningDate;
        this.contractClosureDate = contractClosureDate;
    }

    public int getTenderId() {
        return tenderId;
    }

    public Project getProject() {
        return project;
    }

    public String getTenderReferenceNumber() {
        return tenderReferenceNumber;
    }

    public String getTenderTitle() {
        return tenderTitle;
    }

    public LocalDate getPreparationDate() {
        return preparationDate;
    }

    public LocalDate getAnnouncementDate() {
        return announcementDate;
    }

    public LocalDate getOpeningDate() {
        return openingDate;
    }

    public LocalDate getSubmissionDeadline() {
        return submissionDeadline;
    }

    public LocalDate getEvaluationDate() {
        return evaluationDate;
    }

    public LocalDate getDecisionDate() {
        return decisionDate;
    }

    public String getPublicationChannel() {
        return publicationChannel;
    }

    public String getTenderStatus() {
        return tenderStatus;
    }

    public String getRelevantDocuments() {
        return relevantDocuments;
    }

    public BigDecimal getContractedAmount() {
        return contractedAmount;
    }

    public LocalDate getContractSigningDate() {
        return contractSigningDate;
    }

    public LocalDate getContractClosureDate() {
        return contractClosureDate;
    }
}