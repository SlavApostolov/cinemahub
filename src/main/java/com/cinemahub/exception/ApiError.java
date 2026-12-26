package com.cinemahub.exception;

public record ApiError(int status, String error, String message) {
}
