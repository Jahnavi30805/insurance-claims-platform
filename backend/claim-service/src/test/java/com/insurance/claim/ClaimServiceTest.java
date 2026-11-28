
package com.insurance.claim;

import com.insurance.claim.entity.Claim;
import com.insurance.claim.repository.ClaimRepository;
import com.insurance.claim.service.ClaimService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ClaimService claimService;

    @Test
    void testCreateClaim() {

        Claim claim = new Claim(
                "CLM3001", "POL3001", "Test Claimant",
                50000.0, "Hospital expenses", "PENDING"
        );

        when(claimRepository.existsByClaimNumber("CLM3001"))
                .thenReturn(false);

        when(claimRepository.save(claim)).thenReturn(claim);

        Claim result = claimService.createClaim(claim);

        assertNotNull(result);
        assertEquals("CLM3001", result.getClaimNumber());

        verify(claimRepository).save(claim);
    }

    @Test
    void testDuplicateClaim() {

        Claim claim = new Claim(
                "CLM3001", "POL3001", "Test Claimant",
                50000.0, "Hospital expenses", "PENDING"
        );

        when(claimRepository.existsByClaimNumber("CLM3001"))
                .thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> claimService.createClaim(claim)
        );

        verify(claimRepository, never()).save(any(Claim.class));
    }

    @Test
    void testGetAllClaims() {

        List<Claim> claims = List.of(
                new Claim("CLM3001", "POL3001", "User One",
                        50000.0, "Hospital expenses", "PENDING"),
                new Claim("CLM3002", "POL3002", "User Two",
                        30000.0, "Medical expenses", "PENDING")
        );

        when(claimRepository.findAll()).thenReturn(claims);

        List<Claim> result = claimService.getAllClaims();

        assertEquals(2, result.size());
    }

    @Test
    void testGetClaimByNumber() {

        Claim claim = new Claim(
                "CLM3001", "POL3001", "Test Claimant",
                50000.0, "Hospital expenses", "PENDING"
        );

        when(claimRepository.findByClaimNumber("CLM3001"))
                .thenReturn(Optional.of(claim));

        Optional<Claim> result =
                claimService.getClaimByNumber("CLM3001");

        assertTrue(result.isPresent());
        assertEquals("CLM3001", result.get().getClaimNumber());
    }

    @Test
    void testValidatePolicy() {

        when(restTemplate.getForObject(
                "http://policy-service/api/policies/POL3001/validate",
                Boolean.class
        )).thenReturn(true);

        boolean result = claimService.validatePolicy("POL3001");

        assertTrue(result);
    }

    @Test
    void testRequestApproval() {

        when(claimRepository.existsByClaimNumber("CLM3001"))
                .thenReturn(true);

        when(restTemplate.getForObject(
                "http://policy-service/api/policies/POL3001/validate",
                Boolean.class
        )).thenReturn(true);

        when(restTemplate.postForObject(
                eq("http://approval-service/api/approvals"),
                any(ClaimService.ApprovalRequest.class),
                eq(Object.class)
        )).thenReturn(new Object());

        String result = claimService.requestApproval(
                "CLM3001", "POL3001"
        );

        assertEquals(
                "APPROVED: Policy validated and approval recorded",
                result
        );
    }

    @Test
    void testRejectApprovalForInvalidPolicy() {

        when(claimRepository.existsByClaimNumber("CLM3001"))
                .thenReturn(true);

        when(restTemplate.getForObject(
                "http://policy-service/api/policies/POL3001/validate",
                Boolean.class
        )).thenReturn(false);

        String result = claimService.requestApproval(
                "CLM3001", "POL3001"
        );

        assertEquals(
                "REJECTED: Policy is invalid or inactive",
                result
        );

        verify(restTemplate, never()).postForObject(
                anyString(), any(), eq(Object.class)
        );
    }
}
