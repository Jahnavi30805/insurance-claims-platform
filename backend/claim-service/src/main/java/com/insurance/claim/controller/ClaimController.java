
package com.insurance.claim.controller;

import com.insurance.claim.entity.Claim;
import com.insurance.claim.service.ClaimService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    // 1. Health Check
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Claim Service is running");
    }

    // 2. Create Claim
    @PostMapping
    public ResponseEntity<Claim> createClaim(
            @Valid @RequestBody Claim claim) {

        Claim savedClaim = claimService.createClaim(claim);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedClaim);
    }

    // 3. Get All Claims
    @GetMapping
    public ResponseEntity<List<Claim>> getAllClaims() {
        return ResponseEntity.ok(claimService.getAllClaims());
    }

    // 4. Get Claim by Claim Number
    @GetMapping("/{claimNumber}")
    public ResponseEntity<Claim> getClaim(
            @PathVariable String claimNumber) {

        return claimService.getClaimByNumber(claimNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 5. Get Claims by Policy Number
    @GetMapping("/policy/{policyNumber}")
    public ResponseEntity<List<Claim>> getClaimsByPolicy(
            @PathVariable String policyNumber) {

        return ResponseEntity.ok(
                claimService.getClaimByPolicyNumber(policyNumber));
    }

    // 6. Update Claim
    @PutMapping("/{claimNumber}")
    public ResponseEntity<Claim> updateClaim(
            @PathVariable String claimNumber,
            @Valid @RequestBody Claim claim) {

        return claimService.updateClaim(claimNumber, claim)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 7. Delete Claim
    @DeleteMapping("/{claimNumber}")
    public ResponseEntity<Void> deleteClaim(
            @PathVariable String claimNumber) {

        boolean deleted = claimService.deleteClaim(claimNumber);

        if (deleted) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    // 8. Validate Policy
    @GetMapping("/validate-policy/{policyNumber}")
    public ResponseEntity<Boolean> validatePolicy(
            @PathVariable String policyNumber) {

        return ResponseEntity.ok(
                claimService.validatePolicy(policyNumber));
    }

    // 9. Process Claim Approval
    @PostMapping("/process-approval")
    public ResponseEntity<String> processApproval(
            @RequestParam String claimNumber,
            @RequestParam String policyNumber) {

        return ResponseEntity.ok(
                claimService.requestApproval(
                        claimNumber, policyNumber));
    }
}
