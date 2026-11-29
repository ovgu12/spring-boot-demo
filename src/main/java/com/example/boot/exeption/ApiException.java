package com.example.boot.exeption;

import lombok.Getter;

@Getter
public class ApiException extends RuntimeException {
    private final ErrorCodeEnum code;

    private ApiException(ErrorCodeEnum code, String message) {
        super(message);
        this.code = code;
    }

    public static ApiException notFound() {
        return new ApiException(ErrorCodeEnum.NOT_FOUND, "Resource not found");
    }

    public static ApiException notFound(String message) {
        return new ApiException(ErrorCodeEnum.NOT_FOUND, message);
    }

    public static ApiException notValid(String message) {
        return new ApiException(ErrorCodeEnum.NOT_VALID, message);
    }
}
