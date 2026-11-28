
package com.insurance.approval.repository;

import com.insurance.approval.entity.Approval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApprovalRepository extends JpaRepository<Approval, Long> {

    Optional<Approval> findByClaimNumber(String claimNumber);

    List<Approval> findByPolicyNumber(String policyNumber);

    boolean existsByClaimNumber(String claimNumber);
}
