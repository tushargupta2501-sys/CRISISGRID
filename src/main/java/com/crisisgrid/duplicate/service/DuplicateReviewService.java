package com.crisisgrid.duplicate.service;

import com.crisisgrid.duplicate.domain.DuplicateAssessment;
import com.crisisgrid.duplicate.domain.DuplicateStatus;
import com.crisisgrid.duplicate.dto.DuplicateReviewRequest;
import com.crisisgrid.duplicate.exception.InvalidDuplicateReviewException;
import com.crisisgrid.duplicate.repository.DuplicateAssessmentRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DuplicateReviewService {

    private final DuplicateAssessmentRepository assessmentRepository;

    public DuplicateReviewService(
            DuplicateAssessmentRepository assessmentRepository
    ) {
        this.assessmentRepository = assessmentRepository;
    }

    public DuplicateAssessment reviewAssessment(
            UUID assessmentId,
            DuplicateReviewRequest request
    ) {

        DuplicateAssessment assessment = assessmentRepository
                .findById(assessmentId)
                .orElseThrow(() -> new InvalidDuplicateReviewException(
                        "Duplicate assessment not found: " + assessmentId
                ));

        if (assessment.getStatus() == DuplicateStatus.CONFIRMED
                || assessment.getStatus() == DuplicateStatus.REJECTED) {

            throw new InvalidDuplicateReviewException(
                    "This duplicate assessment has already been reviewed."
            );
        }

        if (request.action() == DuplicateReviewRequest.ReviewAction.CONFIRM) {
            assessment.confirm();
        } else {
            assessment.reject();
        }

        return assessmentRepository.save(assessment);
    }
}