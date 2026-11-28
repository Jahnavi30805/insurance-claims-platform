
package com.insurance.approval.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "approvals")
public class Approval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    @NotBlank(message = "Claim number is required")
    private String claimNumber;

    @Column(nullable = false)
    @NotBlank(message = "Policy number is required")
    private String policyNumber;

    @Column(nullable = false)
    @NotBlank(message = "Decision is required")
    private String decision;

    private String remarks;

    public Approval() {
    }

    public Approval(String claimNumber, String policyNumber,
                    String decision, String remarks) {
        this.claimNumber = claimNumber;
        this.policyNumber = policyNumber;
        this.decision = decision;
        this.remarks = remarks;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClaimNumber() {
        return claimNumber;
    }

    public void setClaimNumber(String claimNumber) {
        this.claimNumber = claimNumber;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
