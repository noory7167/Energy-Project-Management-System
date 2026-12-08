package com.energy.pmu.models;

import javax.persistence.*;

@Entity
@Table(name = "organization", schema = "public")

@NamedQueries({
    @NamedQuery(
        name = "Organization.findAll",
        query = "SELECT o FROM Organization o "
              + "ORDER BY o.organizationName"
    ),

    @NamedQuery(
        name = "Organization.findDonors",
        query = "SELECT o FROM Organization o "
              + "WHERE o.donor = true"
    ),

    @NamedQuery(
        name = "Organization.findBeneficiaries",
        query = "SELECT o FROM Organization o "
              + "WHERE o.beneficiary = true"
    ),

    @NamedQuery(
        name = "Organization.findContractors",
        query = "SELECT o FROM Organization o "
              + "WHERE o.contractor = true"
    )
})

public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "orgid")
    private int orgId;

    @Column(name = "organizationname",
            nullable = false, length = 150)
    private String organizationName;

    @Column(name = "organizationcategory",
            nullable = false, length = 50)
    private String organizationCategory;

    @Column(name = "isbeneficiary", nullable = false)
    private boolean beneficiary;

    @Column(name = "isdonor", nullable = false)
    private boolean donor;

    @Column(name = "iscontractor", nullable = false)
    private boolean contractor;

    @Column(name = "contactperson", length = 100)
    private String contactPerson;

    @Column(name = "phonenumber", length = 30)
    private String phoneNumber;

    @Column(name = "emailaddress", length = 150)
    private String emailAddress;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    // Required by JPA
    public Organization() {
    }

    public Organization(
            int orgId,
            String organizationName,
            String organizationCategory,
            boolean beneficiary,
            boolean donor,
            boolean contractor,
            String contactPerson,
            String phoneNumber,
            String emailAddress,
            String address) {

        this.orgId = orgId;
        this.organizationName = organizationName;
        this.organizationCategory = organizationCategory;
        this.beneficiary = beneficiary;
        this.donor = donor;
        this.contractor = contractor;
        this.contactPerson = contactPerson;
        this.phoneNumber = phoneNumber;
        this.emailAddress = emailAddress;
        this.address = address;
    }

    public int getOrgId() {
        return orgId;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getOrganizationCategory() {
        return organizationCategory;
    }

    public boolean isBeneficiary() {
        return beneficiary;
    }

    public boolean isDonor() {
        return donor;
    }

    public boolean isContractor() {
        return contractor;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public String getAddress() {
        return address;
    }
}