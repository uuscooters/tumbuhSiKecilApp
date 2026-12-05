package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.response;

import java.time.LocalDate;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        LocalDate timeStamp
) {

    public static <T> ApiResponse<T> ok(String message, T data){
        return new ApiResponse<T>(true, message,data, LocalDate.now());
    }

    public static <T> ApiResponse<T> error(String message){
        return new ApiResponse<T>(false, message, null, LocalDate.now());
    }
}
