package com.crisisgrid.hospital.controller;

import com.crisisgrid.hospital.dto.CreateHospitalRequest;
import com.crisisgrid.hospital.dto.HospitalResponse;
import com.crisisgrid.hospital.dto.UpdateBedAvailabilityRequest;
import com.crisisgrid.hospital.dto.UpdateHospitalStatusRequest;
import com.crisisgrid.hospital.service.HospitalOwnershipService;
import com.crisisgrid.hospital.service.HospitalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/hospitals")
public class HospitalController {

    private final HospitalService hospitalService;
    private final HospitalOwnershipService ownershipService;

    public HospitalController(
            HospitalService hospitalService,
            HospitalOwnershipService ownershipService
    ) {
        this.hospitalService = hospitalService;
        this.ownershipService = ownershipService;
    }

    @PostMapping
    public ResponseEntity<HospitalResponse> registerHospital(
            @Valid @RequestBody CreateHospitalRequest request
    ) {
        HospitalResponse response = hospitalService.registerHospital(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<HospitalResponse>> getAllHospitals() {
        return ResponseEntity.ok(hospitalService.getAllHospitals());
    }

    @GetMapping("/{hospitalId}")
    public ResponseEntity<HospitalResponse> getHospitalById(
            @PathVariable UUID hospitalId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        verifyHospitalOwnershipIfRequired(hospitalId, jwt);

        return ResponseEntity.ok(
                hospitalService.getHospitalById(hospitalId)
        );
    }

    @PatchMapping("/{hospitalId}/beds")
    public ResponseEntity<HospitalResponse> updateBedAvailability(
            @PathVariable UUID hospitalId,
            @Valid @RequestBody UpdateBedAvailabilityRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        verifyHospitalOwnershipIfRequired(hospitalId, jwt);

        return ResponseEntity.ok(
                hospitalService.updateBedAvailability(hospitalId, request)
        );
    }

    @PatchMapping("/{hospitalId}/status")
    public ResponseEntity<HospitalResponse> updateHospitalStatus(
            @PathVariable UUID hospitalId,
            @Valid @RequestBody UpdateHospitalStatusRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        verifyHospitalOwnershipIfRequired(hospitalId, jwt);

        return ResponseEntity.ok(
                hospitalService.updateHospitalStatus(hospitalId, request)
        );
    }

    private void verifyHospitalOwnershipIfRequired(
            UUID hospitalId,
            Jwt jwt
    ) {
        if ("HOSPITAL_STAFF".equals(jwt.getClaimAsString("role"))) {
            UUID userAccountId = UUID.fromString(jwt.getSubject());

            ownershipService.verifyOwnership(hospitalId, userAccountId);
        }
    }
}