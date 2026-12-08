package com.energy.pmu.models;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ProjectBeneficiaryId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "projectid")
    private int projectId;

    @Column(name = "orgid")
    private int orgId;

    public ProjectBeneficiaryId() {
    }

    public ProjectBeneficiaryId(int projectId, int orgId) {
        this.projectId = projectId;
        this.orgId = orgId;
    }

    public int getProjectId() {
        return projectId;
    }

    public int getOrgId() {
        return orgId;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof ProjectBeneficiaryId)) {
            return false;
        }

        ProjectBeneficiaryId other =
                (ProjectBeneficiaryId) obj;

        return projectId == other.projectId
                && orgId == other.orgId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(projectId, orgId);
    }
}