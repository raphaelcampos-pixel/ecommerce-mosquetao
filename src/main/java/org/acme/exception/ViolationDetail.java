package org.acme.exception;

public record ViolationDetail(
        String field,
        String message) {

}
