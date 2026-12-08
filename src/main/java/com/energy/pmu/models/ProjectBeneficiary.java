package com.energy.pmu.models;

import javax.persistence.*;

@Entity
@Table(name = "projectbeneficiaries", schema = "public")

@NamedQueries({
    @NamedQuery(
        name = "ProjectBeneficiary.findAll",
        query = "SELECT b FROM ProjectBeneficiary b"
    ),

    @NamedQuery(
        name = "ProjectBeneficiary.findByProject",
        query = "SELECT b FROM ProjectBeneficiary b "
              + "WHERE b.project.projectId = :projectId"
    ),

    @NamedQuery(
        name = "ProjectBeneficiary.findByOrganization",
        query = "SELECT b FROM ProjectBeneficiary b "
              + "WHERE b.organization.orgId = :orgId"
    )
})

public class ProjectBeneficiary {

    @EmbeddedId
    private ProjectBeneficiaryId id;

    @MapsId("projectId")
    @ManyToOne(optional = false)
    @JoinColumn(name = "projectid", nullable = false)
    private Project project;

    @MapsId("orgId")
    @ManyToOne(optional = false)
    @JoinColumn(name = "orgid", nullable = false)
    private Organization organization;

    public ProjectBeneficiary() {
    }

    public ProjectBeneficiary(
            Project project,
            Organization organization) {

        this.project = project;
        this.organization = organization;

        this.id = new ProjectBeneficiaryId(
                project.getProjectId(),
                organization.getOrgId()
        );
    }

    public ProjectBeneficiaryId getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public Organization getOrganization() {
        return organization;
    }
}