package com.energy.pmu.models;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "project", schema = "public")

@NamedQueries({
    @NamedQuery(
        name = "Project.findAll",
        query = "SELECT p FROM Project p ORDER BY p.projectId DESC"
    ),

    @NamedQuery(
        name = "Project.findTypes",
        query = "SELECT DISTINCT p.projectType FROM Project p "
              + "WHERE p.projectType IS NOT NULL "
              + "AND TRIM(p.projectType) <> '' "
              + "ORDER BY p.projectType"
    ),

    @NamedQuery(
        name = "Project.findAreas",
        query = "SELECT DISTINCT p.area FROM Project p "
              + "WHERE p.area IS NOT NULL "
              + "AND TRIM(p.area) <> '' "
              + "ORDER BY p.area"
    )
})

public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "projectid")
    private int projectId;

    @Column(name = "projectreferencenumber", length = 50)
    private String reference;

    @Column(name = "projectname", nullable = false, length = 200)
    private String projectName;

    @Column(name = "projecttype", length = 100)
    private String projectType;

    @Column(name = "area", length = 150)
    private String area;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "startdate")
    private LocalDate startDate;

    @Column(name = "expectedcompletiondate")
    private LocalDate expectedCompletionDate;

    @Column(name = "actualcompletiondate")
    private LocalDate actualCompletionDate;

    @Column(name = "initialestimatedbudget",
            precision = 15, scale = 2)
    private BigDecimal initialEstimatedBudget;

    @Column(name = "adjustedbudget",
            precision = 15, scale = 2)
    private BigDecimal adjustedBudget;

    @Column(name = "budgetcurrency", length = 10)
    private String budgetCurrency;

    @Column(name = "projectstatus",
            nullable = false, length = 50)
    private String status;

    // Required by JPA
    public Project() {
    }

    public Project(
            int projectId,
            String reference,
            String projectName,
            String projectType,
            String area,
            String description,
            LocalDate startDate,
            LocalDate expectedCompletionDate,
            LocalDate actualCompletionDate,
            BigDecimal initialEstimatedBudget,
            BigDecimal adjustedBudget,
            String budgetCurrency,
            String status) {

        this.projectId = projectId;
        this.reference = reference;
        this.projectName = projectName;
        this.projectType = projectType;
        this.area = area;
        this.description = description;

        this.startDate = startDate;
        this.expectedCompletionDate = expectedCompletionDate;
        this.actualCompletionDate = actualCompletionDate;

        this.initialEstimatedBudget = initialEstimatedBudget;
        this.adjustedBudget = adjustedBudget;

        this.budgetCurrency = budgetCurrency;
        this.status = status;
    }

    public int getProjectId() {
        return projectId;
    }

    public String getReference() {
        return reference;
    }

    public String getProjectName() {
        return projectName;
    }

    public String getProjectType() {
        return projectType;
    }

    public String getArea() {
        return area;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getExpectedCompletionDate() {
        return expectedCompletionDate;
    }

    public LocalDate getActualCompletionDate() {
        return actualCompletionDate;
    }

    public BigDecimal getInitialEstimatedBudget() {
        return initialEstimatedBudget;
    }

    public BigDecimal getAdjustedBudget() {
        return adjustedBudget;
    }

    public String getBudgetCurrency() {
        return budgetCurrency;
    }

    public String getStatus() {
        return status;
    }

    @Transient
    public BigDecimal getEffectiveBudget() {

        if (adjustedBudget != null) {
            return adjustedBudget;
        }

        return initialEstimatedBudget;
    }
}