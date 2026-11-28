package com.insurance.policy.controller;

import com.insurance.policy.entity.Policy;
import com.insurance.policy.service.PolicyService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    // 1. Health Check
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Policy Service is running");
    }

    // 2. Create a Policy
    @PostMapping
    public ResponseEntity<Policy> createPolicy(
            @Valid @RequestBody Policy policy) {

        Policy savedPolicy = policyService.createPolicy(policy);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedPolicy);
    }

    // 3. Get All Policies
    @GetMapping
    public ResponseEntity<List<Policy>> getAllPolicies() {

        List<Policy> policies = policyService.getAllPolicies();

        return ResponseEntity.ok(policies);
    }

    // 4. Get Policy by Policy Number
    @GetMapping("/{policyNumber}")
    public ResponseEntity<Policy> getPolicy(
            @PathVariable String policyNumber) {

        return policyService.getPolicyByNumber(policyNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 5. Update Policy
    @PutMapping("/{policyNumber}")
    public ResponseEntity<Policy> updatePolicy(
            @PathVariable String policyNumber,
            @Valid @RequestBody Policy policy) {

        return policyService.updatePolicy(policyNumber, policy)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 6. Delete Policy
    @DeleteMapping("/{policyNumber}")
    public ResponseEntity<Void> deletePolicy(
            @PathVariable String policyNumber) {

        boolean deleted = policyService.deletePolicy(policyNumber);

        if (deleted) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    // 7. Validate Policy
    @GetMapping("/{policyNumber}/validate")
    public ResponseEntity<Boolean> validatePolicy(
            @PathVariable String policyNumber) {

        boolean valid = policyService.isPolicyValid(policyNumber);

        return ResponseEntity.ok(valid);
    }
}