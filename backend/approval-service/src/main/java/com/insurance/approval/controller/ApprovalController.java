
package com.insurance.approval.controller;

import com.insurance.approval.entity.Approval;
import com.insurance.approval.service.ApprovalService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    // 1. Health Check
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Approval Service is running");
    }

    // 2. Create Approval
    @PostMapping
    public ResponseEntity<Approval> createApproval(
            @Valid @RequestBody Approval approval) {

        Approval savedApproval =
                approvalService.createApproval(approval);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedApproval);
    }

    // 3. Get All Approvals
    @GetMapping
    public ResponseEntity<List<Approval>> getAllApprovals() {
        return ResponseEntity.ok(
                approvalService.getAllApprovals());
    }

    // 4. Get Approval by Claim Number
    @GetMapping("/claim/{claimNumber}")
    public ResponseEntity<Approval> getApprovalByClaim(
            @PathVariable String claimNumber) {

        return approvalService
                .getApprovalByClaimNumber(claimNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 5. Get Approvals by Policy Number
    @GetMapping("/policy/{policyNumber}")
    public ResponseEntity<List<Approval>> getApprovalByPolicy(
            @PathVariable String policyNumber) {

        return ResponseEntity.ok(
                approvalService.getApprovalByPolicyNumber(policyNumber));
    }

    // 6. Update Approval
    @PutMapping("/claim/{claimNumber}")
    public ResponseEntity<Approval> updateApproval(
            @PathVariable String claimNumber,
            @Valid @RequestBody Approval approval) {

        return approvalService.updateApproval(claimNumber, approval)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 7. Delete Approval
    @DeleteMapping("/claim/{claimNumber}")
    public ResponseEntity<Void> deleteApproval(
            @PathVariable String claimNumber) {

        boolean deleted =
                approvalService.deleteApproval(claimNumber);

        if (deleted) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
