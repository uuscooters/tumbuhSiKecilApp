package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception;

public class ForbiddenOperationException extends RuntimeException {
    public ForbiddenOperationException(String message) {
        super(message);
    }
}
