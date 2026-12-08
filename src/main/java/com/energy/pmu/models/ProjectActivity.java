package com.energy.pmu.models;

import javax.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "projectactivity", schema = "public")

@NamedQueries({
    @NamedQuery(
        name = "ProjectActivity.findAll",
        query = "SELECT a FROM ProjectActivity a "
              + "ORDER BY a.activityId DESC"
    ),

    @NamedQuery(
        name = "ProjectActivity.findByProject",
        query = "SELECT a FROM ProjectActivity a "
              + "WHERE a.project.projectId = :projectId"
    ),

    @NamedQuery(
        name = "ProjectActivity.findByType",
        query = "SELECT a FROM ProjectActivity a "
              + "WHERE a.activityType = :type"
    ),

    @NamedQuery(
        name = "ProjectActivity.findByUser",
        query = "SELECT a FROM ProjectActivity a "
              + "WHERE a.user.userId = :userId"
    )
})

public class ProjectActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "activityid")
    private int activityId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "projectid", nullable = false)
    private Project project;

    @ManyToOne(optional = false)
    @JoinColumn(name = "userid", nullable = false)
    private AppUser user;

    @Column(name = "activityname", length = 200)
    private String activityName;

    @Column(name = "activitytype",
            nullable = false, length = 50)
    private String activityType;

    @Column(name = "activitydate")
    private LocalDate activityDate;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "activitystatus", length = 50)
    private String activityStatus;

    @Column(name = "responsibleperson", length = 150)
    private String responsiblePerson;

    @Column(name = "findings", columnDefinition = "TEXT")
    private String findings;

    @Column(name = "recommendations", columnDefinition = "TEXT")
    private String recommendations;

    @Column(name = "assessmentoutcome", length = 100)
    private String assessmentOutcome;

    @Column(name = "relevantattachments",
            columnDefinition = "TEXT")
    private String relevantAttachments;

    @Column(name = "targetindicator",
            precision = 12, scale = 2)
    private BigDecimal targetIndicator;

    @Column(name = "achievedindicatorvalue",
            precision = 12, scale = 2)
    private BigDecimal achievedIndicatorValue;

    public ProjectActivity() {
    }

    public ProjectActivity(
            int activityId,
            Project project,
            AppUser user,
            String activityName,
            String activityType,
            LocalDate activityDate,
            String description,
            String activityStatus,
            String responsiblePerson,
            String findings,
            String recommendations,
            String assessmentOutcome,
            String relevantAttachments,
            BigDecimal targetIndicator,
            BigDecimal achievedIndicatorValue) {

        this.activityId = activityId;
        this.project = project;
        this.user = user;
        this.activityName = activityName;
        this.activityType = activityType;
        this.activityDate = activityDate;
        this.description = description;
        this.activityStatus = activityStatus;
        this.responsiblePerson = responsiblePerson;
        this.findings = findings;
        this.recommendations = recommendations;
        this.assessmentOutcome = assessmentOutcome;
        this.relevantAttachments = relevantAttachments;
        this.targetIndicator = targetIndicator;
        this.achievedIndicatorValue = achievedIndicatorValue;
    }

    public int getActivityId() {
        return activityId;
    }

    public Project getProject() {
        return project;
    }

    public AppUser getUser() {
        return user;
    }

    public String getActivityName() {
        return activityName;
    }

    public String getActivityType() {
        return activityType;
    }

    public LocalDate getActivityDate() {
        return activityDate;
    }

    public String getDescription() {
        return description;
    }

    public String getActivityStatus() {
        return activityStatus;
    }

    public String getResponsiblePerson() {
        return responsiblePerson;
    }

    public String getFindings() {
        return findings;
    }

    public String getRecommendations() {
        return recommendations;
    }

    public String getAssessmentOutcome() {
        return assessmentOutcome;
    }

    public String getRelevantAttachments() {
        return relevantAttachments;
    }

    public BigDecimal getTargetIndicator() {
        return targetIndicator;
    }

    public BigDecimal getAchievedIndicatorValue() {
        return achievedIndicatorValue;
    }

    @Transient
    public BigDecimal getAchievementPercentage() {

        if (!"Progress".equals(activityType)
                || targetIndicator == null
                || achievedIndicatorValue == null
                || targetIndicator.compareTo(BigDecimal.ZERO) <= 0) {

            return null;
        }

        return achievedIndicatorValue
                .multiply(BigDecimal.valueOf(100))
                .divide(targetIndicator, 2, RoundingMode.HALF_UP);
    }
}