package org.daniil3006.commonlib.dto;

import lombok.Value;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;

@Value
@AllArgsConstructor
public class ApiResponse<T> {
    boolean success;
    Integer status;
    T data;
    String message;

    public static <T> ApiResponse<T> success(T data, HttpStatus httpStatus) {
        return new <T>ApiResponse<T>(true, httpStatus.value(), data, null);
    }

    public static <T> ApiResponse<T> error(HttpStatus httpStatus, String message) {
        return new <T>ApiResponse<T>(false, httpStatus.value(), null, message);
    }
}
