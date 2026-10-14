package org.acme.exception;

import java.util.List;

public record ProblemDetail(
        String type,
        String title,
        int status,
        String detail,
        String instance,
        List<ViolationDetail> violations) {

}
