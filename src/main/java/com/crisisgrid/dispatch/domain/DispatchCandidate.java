
package com.crisisgrid.dispatch.domain;

import com.crisisgrid.responder.domain.Responder;

public record DispatchCandidate(
        ResourceCandidate resourceCandidate,
        Responder responder
) {}
