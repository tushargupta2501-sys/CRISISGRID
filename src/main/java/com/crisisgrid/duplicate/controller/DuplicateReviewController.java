package com.crisisgrid.duplicate.controller;

import com.crisisgrid.duplicate.domain.DuplicateAssessment;
import com.crisisgrid.duplicate.dto.DuplicateReviewRequest;
import com.crisisgrid.duplicate.dto.DuplicateCheckResponse;
import com.crisisgrid.duplicate.service.DuplicateReviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/duplicates")
public class DuplicateReviewController {

    private final DuplicateReviewService duplicateReviewService;

    public DuplicateReviewController(
            DuplicateReviewService duplicateReviewService
    ) {
        this.duplicateReviewService = duplicateReviewService;
    }

    @PatchMapping("/{assessmentId}/review")
    public ResponseEntity<DuplicateCheckResponse> reviewAssessment(
            @PathVariable UUID assessmentId,
            @Valid @RequestBody DuplicateReviewRequest request
    ) {

        DuplicateAssessment assessment =
                duplicateReviewService.reviewAssessment(
                        assessmentId,
                        request
                );

        return ResponseEntity.ok(
                new DuplicateCheckResponse(assessment)
        );
    }
}