package com.crisisgrid.duplicate.dto;

import jakarta.validation.constraints.NotNull;

public record DuplicateReviewRequest(

        @NotNull(message = "Review action is required")
        ReviewAction action

) {

    public enum ReviewAction {
        CONFIRM,
        REJECT
    }
}