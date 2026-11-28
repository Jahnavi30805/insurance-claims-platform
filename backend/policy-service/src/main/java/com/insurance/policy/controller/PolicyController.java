package com.insurance.policy.controller;

import com.insurance.policy.entity.Policy;
import com.insurance.policy.service.PolicyService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Policy Service is running");
    }

    @PostMapping
    public ResponseEntity<Policy> createPolicy(
            @RequestBody Policy policy) {

        return ResponseEntity.ok(
                policyService.createPolicy(policy)
        );
    }

    @GetMapping("/{policyNumber}")
    public ResponseEntity<Policy> getPolicy(
            @PathVariable String policyNumber) {

        return policyService
                .getPolicyByNumber(policyNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{policyNumber}/validate")
    public ResponseEntity<Boolean> validatePolicy(
            @PathVariable String policyNumber) {

        return ResponseEntity.ok(
                policyService.isPolicyValid(policyNumber)
        );
    }
}