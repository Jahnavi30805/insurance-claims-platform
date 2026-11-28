
package com.insurance.policy;

import com.insurance.policy.entity.Policy;
import com.insurance.policy.repository.PolicyRepository;
import com.insurance.policy.service.PolicyService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    private PolicyRepository policyRepository;

    @InjectMocks
    private PolicyService policyService;

    @Test
    void testCreatePolicy() {

        Policy policy = new Policy(
                "POL3001",
                "Test Holder",
                "HEALTH",
                500000.0,
                "ACTIVE"
        );

        when(policyRepository.existsByPolicyNumber("POL3001"))
                .thenReturn(false);

        when(policyRepository.save(policy))
                .thenReturn(policy);

        Policy result = policyService.createPolicy(policy);

        assertNotNull(result);
        assertEquals("POL3001", result.getPolicyNumber());

        verify(policyRepository).save(policy);
    }

    @Test
    void testDuplicatePolicy() {

        Policy policy = new Policy(
                "POL3001",
                "Test Holder",
                "HEALTH",
                500000.0,
                "ACTIVE"
        );

        when(policyRepository.existsByPolicyNumber("POL3001"))
                .thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> policyService.createPolicy(policy)
        );

        verify(policyRepository, never()).save(any(Policy.class));
    }

    @Test
    void testGetAllPolicies() {

        List<Policy> policies = List.of(
                new Policy("POL3001", "Holder One", "HEALTH", 500000.0, "ACTIVE"),
                new Policy("POL3002", "Holder Two", "LIFE", 800000.0, "ACTIVE")
        );

        when(policyRepository.findAll()).thenReturn(policies);

        List<Policy> result = policyService.getAllPolicies();

        assertEquals(2, result.size());
        verify(policyRepository).findAll();
    }

    @Test
    void testGetPolicyByNumber() {

        Policy policy = new Policy(
                "POL3001",
                "Test Holder",
                "HEALTH",
                500000.0,
                "ACTIVE"
        );

        when(policyRepository.findByPolicyNumber("POL3001"))
                .thenReturn(Optional.of(policy));

        Optional<Policy> result =
                policyService.getPolicyByNumber("POL3001");

        assertTrue(result.isPresent());
        assertEquals("POL3001", result.get().getPolicyNumber());
    }

    @Test
    void testValidPolicy() {

        Policy policy = new Policy(
                "POL3001",
                "Test Holder",
                "HEALTH",
                500000.0,
                "ACTIVE"
        );

        when(policyRepository.findByPolicyNumber("POL3001"))
                .thenReturn(Optional.of(policy));

        boolean result = policyService.isPolicyValid("POL3001");

        assertTrue(result);
    }
}
