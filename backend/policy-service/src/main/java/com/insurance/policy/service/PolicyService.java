package com.insurance.policy.service;

import com.insurance.policy.entity.Policy;
import com.insurance.policy.repository.PolicyRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PolicyService {

    private final PolicyRepository policyRepository;

    public PolicyService(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    public Policy createPolicy(Policy policy) {
        return policyRepository.save(policy);
    }

    public Optional<Policy> getPolicyByNumber(String policyNumber) {
        return policyRepository.findByPolicyNumber(policyNumber);
    }

    public boolean isPolicyValid(String policyNumber) {
        Optional<Policy> policy =
                policyRepository.findByPolicyNumber(policyNumber);

        return policy.isPresent()
                && "ACTIVE".equalsIgnoreCase(policy.get().getStatus());
    }
}