package com.nuaa.uav.fpm.handler;

import com.nuaa.uav.fpm.common.Result;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        String message = ex.getMessage() == null ? "请求体无法解析" : ex.getMessage();
        if (message.contains("Illegal unquoted character") || message.contains("JSON parse error")) {
            message = "请求体包含未转义的换行或控制字符，请将换行转义后再提交 JSON";
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(Result.error(400, message), headers, HttpStatus.BAD_REQUEST);
    }
}
