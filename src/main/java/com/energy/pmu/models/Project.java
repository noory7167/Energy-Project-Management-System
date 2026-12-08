
package com.energy.pmu.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Project {

    private final int projectId;
    private final String reference;
    private final String projectName;
    private final String projectType;
    private final String area;
    private final String description;

    private final LocalDate startDate;
    private final LocalDate expectedCompletionDate;
    private final LocalDate actualCompletionDate;

    private final BigDecimal initialEstimatedBudget;
    private final BigDecimal adjustedBudget;

    private final String budgetCurrency;
    private final String status;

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

    public BigDecimal getEffectiveBudget() {

        if (adjustedBudget != null) {
            return adjustedBudget;
        }

        return initialEstimatedBudget;
    }
}
