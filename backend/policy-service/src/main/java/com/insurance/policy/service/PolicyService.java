
package com.insurance.policy.service;

import com.insurance.policy.entity.Policy;
import com.insurance.policy.repository.PolicyRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PolicyService {

    private final PolicyRepository policyRepository;

    public PolicyService(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    // Create Policy
    public Policy createPolicy(Policy policy) {

        if (policyRepository.existsByPolicyNumber(
                policy.getPolicyNumber())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Policy number already exists"
            );
        }

        return policyRepository.save(policy);
    }

    // Get All Policies
    @Transactional(readOnly = true)
    public List<Policy> getAllPolicies() {
        return policyRepository.findAll();
    }

    // Get Policy by Policy Number
    @Transactional(readOnly = true)
    public Optional<Policy> getPolicyByNumber(String policyNumber) {
        return policyRepository.findByPolicyNumber(policyNumber);
    }

    // Update Policy
    public Optional<Policy> updatePolicy(
            String policyNumber, Policy updatedPolicy) {

        return policyRepository.findByPolicyNumber(policyNumber)
                .map(existingPolicy -> {

                    existingPolicy.setPolicyHolderName(
                            updatedPolicy.getPolicyHolderName());

                    existingPolicy.setPolicyType(
                            updatedPolicy.getPolicyType());

                    existingPolicy.setCoverageAmount(
                            updatedPolicy.getCoverageAmount());

                    existingPolicy.setStatus(
                            updatedPolicy.getStatus());

                    return policyRepository.save(existingPolicy);
                });
    }

    // Delete Policy
    public boolean deletePolicy(String policyNumber) {

        Optional<Policy> policy =
                policyRepository.findByPolicyNumber(policyNumber);

        if (policy.isPresent()) {
            policyRepository.delete(policy.get());
            return true;
        }

        return false;
    }

    // Validate Policy
    @Transactional(readOnly = true)
    public boolean isPolicyValid(String policyNumber) {

        Optional<Policy> policy =
                policyRepository.findByPolicyNumber(policyNumber);

        return policy.isPresent()
                && "ACTIVE".equalsIgnoreCase(
                        policy.get().getStatus());
    }
}
