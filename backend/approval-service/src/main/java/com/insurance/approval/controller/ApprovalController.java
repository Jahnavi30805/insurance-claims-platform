package com.insurance.approval.controller;

import com.insurance.approval.entity.Approval;
import com.insurance.approval.service.ApprovalService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Approval Service is running");
    }

    @PostMapping
    public ResponseEntity<Approval> createApproval(
            @RequestBody Approval approval) {

        return ResponseEntity.ok(
                approvalService.createApproval(approval)
        );
    }

    @GetMapping("/claim/{claimNumber}")
    public ResponseEntity<Approval> getApprovalByClaim(
            @PathVariable String claimNumber) {

        return approvalService
                .getApprovalByClaimNumber(claimNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/policy/{policyNumber}")
    public ResponseEntity<Approval> getApprovalByPolicy(
            @PathVariable String policyNumber) {

        return approvalService
                .getApprovalByPolicyNumber(policyNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}