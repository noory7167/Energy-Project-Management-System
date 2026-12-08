package com.energy.pmu.models;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "conceptnote", schema = "public")

@NamedQueries({
    @NamedQuery(
        name = "ConceptNote.findAll",
        query = "SELECT c FROM ConceptNote c"
    ),

    @NamedQuery(
        name = "ConceptNote.findByProject",
        query = "SELECT c FROM ConceptNote c "
              + "WHERE c.project.projectId = :projectId"
    )
})

public class ConceptNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "conceptnoteid")
    private int conceptNoteId;

    @OneToOne(optional = false)
    @JoinColumn(name = "projectid",
                nullable = false, unique = true)
    private Project project;

    @Column(name = "introduction", columnDefinition = "TEXT")
    private String introduction;

    @Column(name = "objectives", columnDefinition = "TEXT")
    private String objectives;

    @Column(name = "projectdescription", columnDefinition = "TEXT")
    private String projectDescription;

    @Column(name = "proposedactivities", columnDefinition = "TEXT")
    private String proposedActivities;

    @Column(name = "expectedoutputs", columnDefinition = "TEXT")
    private String expectedOutputs;

    @Column(name = "expectedoutcomes", columnDefinition = "TEXT")
    private String expectedOutcomes;

    @Column(name = "estimatedcost",
            precision = 12, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "attachmentpath", columnDefinition = "TEXT")
    private String attachmentPath;

    @Column(name = "preparationdate")
    private LocalDate preparationDate;

    @Column(name = "submissiondate")
    private LocalDate submissionDate;

    @Column(name = "reviewstatus", length = 50)
    private String reviewStatus;

    @Column(name = "approvalstatus", length = 50)
    private String approvalStatus;

    @Column(name = "donorreferencenumber", length = 100)
    private String donorReferenceNumber;

    @Column(name = "reviewnotes", columnDefinition = "TEXT")
    private String reviewNotes;

    public ConceptNote() {
    }

    public ConceptNote(
            int conceptNoteId,
            Project project,
            String introduction,
            String objectives,
            String projectDescription,
            String proposedActivities,
            String expectedOutputs,
            String expectedOutcomes,
            BigDecimal estimatedCost,
            String attachmentPath,
            LocalDate preparationDate,
            LocalDate submissionDate,
            String reviewStatus,
            String approvalStatus,
            String donorReferenceNumber,
            String reviewNotes) {

        this.conceptNoteId = conceptNoteId;
        this.project = project;
        this.introduction = introduction;
        this.objectives = objectives;
        this.projectDescription = projectDescription;
        this.proposedActivities = proposedActivities;
        this.expectedOutputs = expectedOutputs;
        this.expectedOutcomes = expectedOutcomes;
        this.estimatedCost = estimatedCost;
        this.attachmentPath = attachmentPath;
        this.preparationDate = preparationDate;
        this.submissionDate = submissionDate;
        this.reviewStatus = reviewStatus;
        this.approvalStatus = approvalStatus;
        this.donorReferenceNumber = donorReferenceNumber;
        this.reviewNotes = reviewNotes;
    }

    public int getConceptNoteId() {
        return conceptNoteId;
    }

    public Project getProject() {
        return project;
    }

    public String getIntroduction() {
        return introduction;
    }

    public String getObjectives() {
        return objectives;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public String getProposedActivities() {
        return proposedActivities;
    }

    public String getExpectedOutputs() {
        return expectedOutputs;
    }

    public String getExpectedOutcomes() {
        return expectedOutcomes;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public String getAttachmentPath() {
        return attachmentPath;
    }

    public LocalDate getPreparationDate() {
        return preparationDate;
    }

    public LocalDate getSubmissionDate() {
        return submissionDate;
    }

    public String getReviewStatus() {
        return reviewStatus;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public String getDonorReferenceNumber() {
        return donorReferenceNumber;
    }

    public String getReviewNotes() {
        return reviewNotes;
    }
}