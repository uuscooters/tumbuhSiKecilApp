package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
