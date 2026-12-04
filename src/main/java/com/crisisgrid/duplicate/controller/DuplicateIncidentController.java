    package com.crisisgrid.duplicate.controller;

    import com.crisisgrid.duplicate.domain.DuplicateAssessment;
    import com.crisisgrid.duplicate.dto.DuplicateCheckResponse;
    import com.crisisgrid.duplicate.service.DuplicateDetectionService;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;
    import java.util.UUID;

    @RestController
    @RequestMapping("/api/v1/incidents")
    public class DuplicateIncidentController {

        private final DuplicateDetectionService duplicateDetectionService;

        public DuplicateIncidentController(
                DuplicateDetectionService duplicateDetectionService
        ) {
            this.duplicateDetectionService = duplicateDetectionService;
        }

        @PostMapping("/{incidentId}/duplicates/check")
        public ResponseEntity<List<DuplicateCheckResponse>> checkDuplicates(
                @PathVariable UUID incidentId
        ) {

            List<DuplicateAssessment> assessments =
                    duplicateDetectionService.detectDuplicates(incidentId);

            List<DuplicateCheckResponse> response = assessments.stream()
                    .map(DuplicateCheckResponse::new)
                    .toList();

            return ResponseEntity.ok(response);
        }
        @GetMapping("/{incidentId}/duplicates")
        public ResponseEntity<List<DuplicateCheckResponse>> getDuplicateAssessments(
                @PathVariable UUID incidentId
        ) {

            List<DuplicateAssessment> assessments =
                    duplicateDetectionService.getDuplicateAssessments(incidentId);

            List<DuplicateCheckResponse> response = assessments.stream()
                    .map(DuplicateCheckResponse::new)
                    .toList();

            return ResponseEntity.ok(response);
        }
    }