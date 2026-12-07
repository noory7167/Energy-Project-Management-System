
package com.energy.pmu.models;

import java.time.LocalDate;

public class ProjectSummary {

    private final int projectId;
    private final String reference;
    private final String projectName;
    private final String area;
    private final String budget;
    private final String status;

    private String projectType;
    private LocalDate expectedCompletionDate;
    private boolean fundingGap;

    // Constructor for Dashboard
    public ProjectSummary(int projectId, String reference,
            String projectName, String area,
            String budget, String status) {

        this.projectId = projectId;
        this.reference = reference;
        this.projectName = projectName;
        this.area = area;
        this.budget = budget;
        this.status = status;
    }

    // Constructor for Projects Management
    public ProjectSummary(int projectId, String reference,
            String projectName, String area, String budget,
            String status, String projectType,
            LocalDate expectedCompletionDate) {

        this(projectId, reference, projectName,
                area, budget, status);

        this.projectType = projectType;
        this.expectedCompletionDate = expectedCompletionDate;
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

    public String getArea() {
        return area;
    }

    public String getBudget() {
        return budget;
    }

    public String getStatus() {
        return status;
    }

    public String getProjectType() {
        return projectType;
    }

    public LocalDate getExpectedCompletionDate() {
        return expectedCompletionDate;
    }
    public boolean hasFundingGap() {
    return fundingGap;
}

public void setFundingGap(boolean fundingGap) {
    this.fundingGap = fundingGap;
}
}
