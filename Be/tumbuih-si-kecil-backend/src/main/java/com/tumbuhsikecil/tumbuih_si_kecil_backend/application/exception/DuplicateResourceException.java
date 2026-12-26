package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
