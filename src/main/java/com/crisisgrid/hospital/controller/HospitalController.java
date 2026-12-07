
package com.crisisgrid.hospital.controller;

import com.crisisgrid.hospital.dto.CreateHospitalRequest;
import com.crisisgrid.hospital.dto.HospitalResponse;
import com.crisisgrid.hospital.dto.UpdateBedAvailabilityRequest;
import com.crisisgrid.hospital.dto.UpdateHospitalStatusRequest;
import com.crisisgrid.hospital.service.HospitalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/hospitals")
public class HospitalController {

    private final HospitalService hospitalService;

    public HospitalController(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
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
            @PathVariable UUID hospitalId
    ) {
        return ResponseEntity.ok(
                hospitalService.getHospitalById(hospitalId)
        );
    }

    @PatchMapping("/{hospitalId}/beds")
    public ResponseEntity<HospitalResponse> updateBedAvailability(
            @PathVariable UUID hospitalId,
            @Valid @RequestBody UpdateBedAvailabilityRequest request
    ) {
        return ResponseEntity.ok(
                hospitalService.updateBedAvailability(hospitalId, request)
        );
    }

    @PatchMapping("/{hospitalId}/status")
    public ResponseEntity<HospitalResponse> updateHospitalStatus(
            @PathVariable UUID hospitalId,
            @Valid @RequestBody UpdateHospitalStatusRequest request
    ) {
        return ResponseEntity.ok(
                hospitalService.updateHospitalStatus(hospitalId, request)
        );
    }
}
