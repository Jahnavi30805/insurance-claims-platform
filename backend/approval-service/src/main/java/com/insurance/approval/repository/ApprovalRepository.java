package com.insurance.approval.repository;

import com.insurance.approval.entity.Approval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApprovalRepository extends JpaRepository<Approval, Long> {

    Optional<Approval> findByClaimNumber(String claimNumber);

    Optional<Approval> findByPolicyNumber(String policyNumber);
}